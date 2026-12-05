package com.example.data.repository

import com.example.data.local.BackupSerializer
import com.example.data.local.BudgetDao
import com.example.data.local.BudgetEntity
import com.example.data.local.CustomCategoryDao
import com.example.data.local.CustomCategoryEntity
import com.example.data.local.ExchangeRateDao
import com.example.data.local.ExchangeRateEntity
import com.example.data.local.RecurringRuleDao
import com.example.data.local.RecurringRuleEntity
import com.example.data.local.RupiyalSathaBackup
import com.example.data.local.SavingsGoalDao
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TransactionDao
import com.example.data.local.TransactionEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserProfileDao
import com.example.data.local.UserProfileEntity
import com.example.data.model.AppLanguage
import com.example.data.model.FamilyRole
import com.example.data.model.ProfileIds
import com.example.data.model.RecurringFrequency
import com.example.data.model.SupportedCurrencies
import com.example.data.model.ThemePreference
import com.example.data.remote.ExchangeRateApi
import com.example.data.remote.ExchangeRateMapper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import java.util.Calendar

data class ProfileExportPayload(
    val content: String,
    val recordCount: Int,
    val profileSlug: String
)

class FinanceRepository(
    private val userProfileDao: UserProfileDao,
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao,
    private val recurringRuleDao: RecurringRuleDao,
    private val exchangeRateDao: ExchangeRateDao,
    private val customCategoryDao: CustomCategoryDao,
    private val savingsGoalDao: SavingsGoalDao,
    private val preferencesRepository: UserPreferencesRepository,
    private val exchangeRateApi: ExchangeRateApi
) {
    val userProfiles: Flow<List<UserProfileEntity>> = userProfileDao.observeAllProfiles()
    val transactions: Flow<List<TransactionEntity>> = transactionDao.observeAllTransactions()
    val budgets: Flow<List<BudgetEntity>> = budgetDao.observeAllBudgets()
    val recurringRules: Flow<List<RecurringRuleEntity>> = recurringRuleDao.observeAllRules()
    val customCategories: Flow<List<CustomCategoryEntity>> = customCategoryDao.observeAllCustomCategories()
    val savingsGoals: Flow<List<SavingsGoalEntity>> = savingsGoalDao.observeAllGoals()
    val userPreferences: Flow<UserPreferences> = preferencesRepository.preferences

    val exchangeRatesMap: Flow<Map<String, Double>> = combine(
        preferencesRepository.storedExchangeRates,
        exchangeRateDao.observeAllRates()
    ) { dataStoreRates, roomRates ->
        val map = SupportedCurrencies.all.associate { it.code to it.defaultLkrPerUnit }.toMutableMap()
        roomRates.forEach { rate ->
            if (rate.lkrPerUnit > 0.0) {
                map[rate.currencyCode] = rate.lkrPerUnit
            }
        }
        // DataStore rates written by DailyExchangeRateService / custom edits take priority
        dataStoreRates.forEach { (code, rate) ->
            if (rate > 0.0 && rate != SupportedCurrencies.byCode(code).defaultLkrPerUnit) {
                map[code] = rate
            }
        }
        map["LKR"] = 1.0
        map
    }

    suspend fun ensureDefaultProfileSeeded() = withContext(Dispatchers.IO) {
        if (userProfileDao.getAllProfilesOnce().isEmpty()) {
            userProfileDao.upsert(
                UserProfileEntity(
                    id = ProfileIds.DEFAULT_ME,
                    name = "Me",
                    roleKey = FamilyRole.ME.key,
                    colorHex = ProfileIds.PRESET_COLORS.first()
                )
            )
        }
    }

    suspend fun ensureDefaultRatesSeeded() = withContext(Dispatchers.IO) {
        if (exchangeRateDao.getAllRatesOnce().isEmpty()) {
            val now = System.currentTimeMillis()
            val defaults = SupportedCurrencies.all.map { spec ->
                ExchangeRateEntity(
                    currencyCode = spec.code,
                    lkrPerUnit = spec.defaultLkrPerUnit,
                    updatedAtMillis = now,
                    isLive = false
                )
            }
            exchangeRateDao.upsertAll(defaults)
        }
    }

    suspend fun setActiveProfileId(profileId: String) {
        preferencesRepository.setActiveProfileId(profileId)
    }

    suspend fun upsertUserProfile(profile: UserProfileEntity) = withContext(Dispatchers.IO) {
        userProfileDao.upsert(profile)
    }

    suspend fun deleteUserProfile(profileId: String) = withContext(Dispatchers.IO) {
        if (profileId == ProfileIds.DEFAULT_ME) return@withContext
        ensureDefaultProfileSeeded()
        transactionDao.reassignProfile(profileId, ProfileIds.DEFAULT_ME)
        recurringRuleDao.reassignProfile(profileId, ProfileIds.DEFAULT_ME)
        savingsGoalDao.reassignProfile(profileId, ProfileIds.DEFAULT_ME)
        budgetDao.deleteByProfileId(profileId)
        userProfileDao.deleteById(profileId)
    }

    suspend fun addOrUpdateTransaction(entity: TransactionEntity) = withContext(Dispatchers.IO) {
        if (entity.id == 0L) {
            transactionDao.insert(entity)
        } else {
            transactionDao.update(entity)
        }
    }

    suspend fun deleteTransaction(id: Long) = withContext(Dispatchers.IO) {
        transactionDao.deleteById(id)
    }

    suspend fun upsertCustomCategory(category: CustomCategoryEntity) = withContext(Dispatchers.IO) {
        customCategoryDao.upsert(category)
    }

    suspend fun deleteCustomCategory(id: String) = withContext(Dispatchers.IO) {
        customCategoryDao.deleteById(id)
    }

    suspend fun upsertBudget(budget: BudgetEntity) = withContext(Dispatchers.IO) {
        budgetDao.upsert(budget)
    }

    suspend fun setPredefinedMonthlyBudgetLkr(limitLkr: Double) {
        preferencesRepository.setPredefinedMonthlyBudgetLkr(limitLkr)
    }

    suspend fun deleteBudget(profileId: String, categoryId: String) = withContext(Dispatchers.IO) {
        budgetDao.deleteByProfileAndCategory(profileId, categoryId)
    }

    suspend fun addOrUpdateRecurringRule(rule: RecurringRuleEntity) = withContext(Dispatchers.IO) {
        if (rule.id == 0L) {
            recurringRuleDao.insert(rule)
        } else {
            recurringRuleDao.update(rule)
        }
    }

    suspend fun deleteRecurringRule(id: Long) = withContext(Dispatchers.IO) {
        recurringRuleDao.deleteById(id)
    }

    suspend fun logRecurringRuleNow(
        rule: RecurringRuleEntity,
        ratesLkrPerUnit: Map<String, Double>
    ) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val lkrAmount = SupportedCurrencies.convertToLkr(
            originalAmount = rule.amountOriginal,
            currencyCode = rule.currencyCode,
            ratesLkrPerUnit = ratesLkrPerUnit
        )
        transactionDao.insert(
            TransactionEntity(
                title = rule.title,
                amountOriginal = rule.amountOriginal,
                currencyCode = rule.currencyCode,
                amountInLkr = lkrAmount,
                type = rule.type,
                categoryId = rule.categoryId,
                paymentMethod = rule.paymentMethod,
                note = rule.note,
                timestampMillis = now,
                recurringRuleId = rule.id,
                profileId = rule.profileId
            )
        )
        val nextDue = computeNextDueMillis(
            baseMillis = maxOf(rule.nextDueMillis, now),
            frequency = rule.recurringFrequency
        )
        recurringRuleDao.update(rule.copy(nextDueMillis = nextDue))
    }

    suspend fun addOrUpdateSavingsGoal(goal: SavingsGoalEntity) = withContext(Dispatchers.IO) {
        if (goal.id == 0L) {
            savingsGoalDao.insert(goal)
        } else {
            savingsGoalDao.update(goal)
        }
    }

    suspend fun addContributionToGoal(
        goal: SavingsGoalEntity,
        amountOriginal: Double,
        currencyCode: String,
        ratesLkrPerUnit: Map<String, Double>
    ) = withContext(Dispatchers.IO) {
        val addedLkr = SupportedCurrencies.convertToLkr(amountOriginal, currencyCode, ratesLkrPerUnit)
        val newSavedLkr = (goal.savedInLkr + addedLkr).coerceAtLeast(0.0)
        val goalRate = ratesLkrPerUnit[goal.currencyCode]?.takeIf { it > 0.0 }
            ?: SupportedCurrencies.byCode(goal.currencyCode).defaultLkrPerUnit
        val newSavedOriginal = newSavedLkr / goalRate
        savingsGoalDao.update(
            goal.copy(
                savedAmountOriginal = newSavedOriginal,
                savedInLkr = newSavedLkr
            )
        )
    }

    suspend fun deleteSavingsGoal(id: Long) = withContext(Dispatchers.IO) {
        savingsGoalDao.deleteById(id)
    }

    suspend fun setReminderSettings(enabled: Boolean, hour: Int, minute: Int) {
        preferencesRepository.setReminderSettings(enabled, hour, minute)
    }

    suspend fun setLanguage(language: AppLanguage) {
        preferencesRepository.setLanguage(language)
    }

    suspend fun setDisplayCurrency(code: String) {
        preferencesRepository.setDisplayCurrency(code)
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        preferencesRepository.setThemePreference(theme)
    }

    suspend fun setAutoFetchRates(enabled: Boolean) {
        preferencesRepository.setAutoFetchRates(enabled)
    }

    suspend fun saveCustomRate(currencyCode: String, lkrPerUnit: Double) = withContext(Dispatchers.IO) {
        if (lkrPerUnit <= 0.0) return@withContext
        preferencesRepository.saveSingleExchangeRate(currencyCode, lkrPerUnit)
        exchangeRateDao.upsertAll(
            listOf(
                ExchangeRateEntity(
                    currencyCode = currencyCode,
                    lkrPerUnit = lkrPerUnit,
                    updatedAtMillis = System.currentTimeMillis(),
                    isLive = false
                )
            )
        )
    }

    suspend fun syncLiveExchangeRates(): Boolean = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        try {
            val response = exchangeRateApi.getLatestLkrRates()
            if (response.result.equals("success", ignoreCase = true) && response.rates.isNotEmpty()) {
                val parsedRates = ExchangeRateMapper.parseLkrPerUnitRates(response.rates)
                if (parsedRates.isNotEmpty()) {
                    preferencesRepository.saveExchangeRates(
                        ratesLkrPerUnit = parsedRates,
                        timestampMillis = now,
                        wasLive = true
                    )
                    val updatedRates = parsedRates.map { (code, lkrPerUnit) ->
                        ExchangeRateEntity(
                            currencyCode = code,
                            lkrPerUnit = lkrPerUnit,
                            updatedAtMillis = now,
                            isLive = true
                        )
                    }
                    exchangeRateDao.upsertAll(updatedRates)
                    return@withContext true
                }
            }
            preferencesRepository.updateRateSyncStatus(now, wasLive = false)
            false
        } catch (_: Throwable) {
            preferencesRepository.updateRateSyncStatus(now, wasLive = false)
            false
        }
    }

    suspend fun exportBackupJson(): String = exportProfileBackupJson(ProfileIds.ALL).content

    suspend fun exportCsv(): String = exportProfileCsv(ProfileIds.ALL).content

    suspend fun exportProfileBackupJson(profileId: String): ProfileExportPayload = withContext(Dispatchers.IO) {
        val allProfiles = userProfileDao.getAllProfilesOnce()
        val isAll = profileId == ProfileIds.ALL
        val scopedProfiles = if (isAll) {
            allProfiles
        } else {
            allProfiles.filter { it.id == profileId }
        }
        val scopedTransactions = if (isAll) {
            transactionDao.getAllTransactionsOnce()
        } else {
            transactionDao.getTransactionsForProfileOnce(profileId)
        }
        val scopedBudgets = if (isAll) {
            budgetDao.getAllBudgetsOnce()
        } else {
            budgetDao.getBudgetsForProfileOnce(profileId)
        }
        val scopedRules = if (isAll) {
            recurringRuleDao.getAllRulesOnce()
        } else {
            recurringRuleDao.getRulesForProfileOnce(profileId)
        }
        val scopedGoals = if (isAll) {
            savingsGoalDao.getAllGoalsOnce()
        } else {
            savingsGoalDao.getGoalsForProfileOnce(profileId)
        }
        val customCategories = customCategoryDao.getAllCustomCategoriesOnce()
        val profileSlug = if (isAll) {
            "all_family"
        } else {
            scopedProfiles.firstOrNull()?.name?.takeIf { it.isNotBlank() } ?: profileId
        }
        val backup = RupiyalSathaBackup(
            userProfiles = scopedProfiles,
            transactions = scopedTransactions,
            budgets = scopedBudgets,
            recurringRules = scopedRules,
            customCategories = customCategories,
            savingsGoals = scopedGoals
        )
        ProfileExportPayload(
            content = BackupSerializer.toJson(backup),
            recordCount = scopedTransactions.size,
            profileSlug = profileSlug
        )
    }

    suspend fun exportProfileCsv(profileId: String): ProfileExportPayload = withContext(Dispatchers.IO) {
        val allProfiles = userProfileDao.getAllProfilesOnce()
        val profilesById = allProfiles.associateBy { it.id }
        val isAll = profileId == ProfileIds.ALL
        val scopedTransactions = if (isAll) {
            transactionDao.getAllTransactionsOnce()
        } else {
            transactionDao.getTransactionsForProfileOnce(profileId)
        }
        val profileSlug = if (isAll) {
            "all_family"
        } else {
            profilesById[profileId]?.name?.takeIf { it.isNotBlank() } ?: profileId
        }
        ProfileExportPayload(
            content = BackupSerializer.toCsv(scopedTransactions, profilesById),
            recordCount = scopedTransactions.size,
            profileSlug = profileSlug
        )
    }

    suspend fun restoreBackupJson(
        json: String,
        replaceExisting: Boolean = false
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val backup = BackupSerializer.fromJson(json)
                ?: error("Invalid Rupiyal Satha backup JSON")

            if (replaceExisting) {
                transactionDao.deleteAll()
                budgetDao.deleteAll()
                recurringRuleDao.deleteAll()
                customCategoryDao.deleteAll()
                savingsGoalDao.deleteAll()
                userProfileDao.deleteAll()
            }

            if (backup.userProfiles.isNotEmpty()) {
                userProfileDao.insertAll(backup.userProfiles)
            }
            ensureDefaultProfileSeeded()

            if (backup.customCategories.isNotEmpty()) {
                customCategoryDao.insertAll(backup.customCategories)
            }
            if (backup.budgets.isNotEmpty()) {
                budgetDao.insertAll(backup.budgets)
            }
            if (backup.transactions.isNotEmpty()) {
                transactionDao.insertAll(backup.transactions)
            }
            if (backup.recurringRules.isNotEmpty()) {
                recurringRuleDao.insertAll(backup.recurringRules)
            }
            if (backup.savingsGoals.isNotEmpty()) {
                savingsGoalDao.insertAll(backup.savingsGoals)
            }
            Unit
        }
    }

    suspend fun clearAllLocalData() = withContext(Dispatchers.IO) {
        transactionDao.deleteAll()
        budgetDao.deleteAll()
        recurringRuleDao.deleteAll()
        customCategoryDao.deleteAll()
        savingsGoalDao.deleteAll()
        userProfileDao.deleteAll()
        ensureDefaultProfileSeeded()
        preferencesRepository.setActiveProfileId(ProfileIds.DEFAULT_ME)
    }

    companion object {
        fun computeNextDueMillis(baseMillis: Long, frequency: RecurringFrequency): Long {
            val cal = Calendar.getInstance().apply { timeInMillis = baseMillis }
            when (frequency) {
                RecurringFrequency.WEEKLY -> cal.add(Calendar.WEEK_OF_YEAR, 1)
                RecurringFrequency.MONTHLY -> cal.add(Calendar.MONTH, 1)
                RecurringFrequency.YEARLY -> cal.add(Calendar.YEAR, 1)
            }
            return cal.timeInMillis
        }
    }
}
