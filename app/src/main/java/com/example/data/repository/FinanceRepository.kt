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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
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

    val exchangeRatesMap: Flow<Map<String, Double>> = exchangeRateDao.observeAllRates().map { list ->
        val map = SupportedCurrencies.all.associate { it.code to it.defaultLkrPerUnit }.toMutableMap()
        list.forEach { entity ->
            if (entity.lkrPerUnit > 0.0) {
                map[entity.currencyCode] = entity.lkrPerUnit
            }
        }
        map["LKR"] = 1.0
        map
    }

    suspend fun ensureDefaultProfileSeeded(defaultName: String = "Me") {
        val existing = userProfileDao.getAllProfilesOnce()
        if (existing.isEmpty()) {
            userProfileDao.upsert(
                UserProfileEntity(
                    id = ProfileIds.DEFAULT_ME,
                    name = defaultName,
                    roleKey = FamilyRole.ME.key,
                    colorHex = ProfileIds.PRESET_COLORS.first()
                )
            )
        }
    }

    suspend fun upsertUserProfile(profile: UserProfileEntity) = userProfileDao.upsert(profile)

    suspend fun deleteUserProfile(profileId: String) {
        if (profileId == ProfileIds.DEFAULT_ME) return
        ensureDefaultProfileSeeded()
        transactionDao.reassignProfile(profileId, ProfileIds.DEFAULT_ME)
        recurringRuleDao.reassignProfile(profileId, ProfileIds.DEFAULT_ME)
        savingsGoalDao.reassignProfile(profileId, ProfileIds.DEFAULT_ME)
        budgetDao.deleteByProfileId(profileId)
        userProfileDao.deleteById(profileId)
    }

    suspend fun setActiveProfileId(profileId: String) = preferencesRepository.setActiveProfileId(profileId)

    suspend fun ensureDefaultRatesSeeded() {
        val existing = exchangeRateDao.getAllRatesOnce()
        if (existing.isEmpty()) {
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

    suspend fun syncLiveExchangeRates(): Boolean = withContext(Dispatchers.IO) {
        ensureDefaultRatesSeeded()
        val response = runCatching { exchangeRateApi.getLatestLkrRates() }.getOrNull()
        if (response != null && response.result.equals("success", ignoreCase = true) && response.rates.isNotEmpty()) {
            val now = System.currentTimeMillis()
            val updatedEntities = SupportedCurrencies.all.mapNotNull { spec ->
                if (spec.code == "LKR") {
                    ExchangeRateEntity("LKR", 1.0, now, isLive = true)
                } else {
                    val rateFromLkr = response.rates[spec.code]
                    if (rateFromLkr != null && rateFromLkr > 0.0) {
                        ExchangeRateEntity(
                            currencyCode = spec.code,
                            lkrPerUnit = 1.0 / rateFromLkr,
                            updatedAtMillis = now,
                            isLive = true
                        )
                    } else {
                        null
                    }
                }
            }
            if (updatedEntities.isNotEmpty()) {
                exchangeRateDao.upsertAll(updatedEntities)
                preferencesRepository.updateRateSyncStatus(now, wasLive = true)
                return@withContext true
            }
        }
        false
    }

    suspend fun saveCustomRate(currencyCode: String, lkrPerUnit: Double) {
        if (currencyCode == "LKR" || lkrPerUnit <= 0.0) return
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

    suspend fun addOrUpdateTransaction(entity: TransactionEntity) {
        if (entity.id == 0L) {
            transactionDao.insert(entity)
        } else {
            transactionDao.update(entity)
        }
    }

    suspend fun deleteTransaction(id: Long) = transactionDao.deleteById(id)

    suspend fun upsertBudget(budget: BudgetEntity) = budgetDao.upsert(budget)

    suspend fun deleteBudget(profileId: String, categoryId: String) =
        budgetDao.deleteByProfileAndCategory(profileId, categoryId)

    suspend fun addOrUpdateRecurringRule(rule: RecurringRuleEntity) {
        if (rule.id == 0L) {
            recurringRuleDao.insert(rule)
        } else {
            recurringRuleDao.update(rule)
        }
    }

    suspend fun deleteRecurringRule(id: Long) = recurringRuleDao.deleteById(id)

    suspend fun logRecurringRuleNow(rule: RecurringRuleEntity, currentRates: Map<String, Double>) {
        val now = System.currentTimeMillis()
        val lkrAmount = SupportedCurrencies.convertToLkr(rule.amountOriginal, rule.currencyCode, currentRates)
        val tx = TransactionEntity(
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
        transactionDao.insert(tx)
        val nextDue = computeNextDueMillis(maxOf(rule.nextDueMillis, now), rule.recurringFrequency)
        recurringRuleDao.update(rule.copy(nextDueMillis = nextDue))
    }

    suspend fun upsertCustomCategory(category: CustomCategoryEntity) = customCategoryDao.upsert(category)

    suspend fun deleteCustomCategory(id: String) = customCategoryDao.deleteById(id)

    suspend fun addOrUpdateSavingsGoal(goal: SavingsGoalEntity) {
        if (goal.id == 0L) {
            savingsGoalDao.insert(goal)
        } else {
            savingsGoalDao.update(goal)
        }
    }

    suspend fun deleteSavingsGoal(id: Long) = savingsGoalDao.deleteById(id)

    suspend fun addContributionToGoal(
        goal: SavingsGoalEntity,
        addedAmountOriginal: Double,
        addedCurrencyCode: String,
        currentRates: Map<String, Double>
    ) {
        val addedLkr = SupportedCurrencies.convertToLkr(addedAmountOriginal, addedCurrencyCode, currentRates)
        val newSavedInLkr = goal.savedInLkr + addedLkr
        val goalCurrencyRate = currentRates[goal.currencyCode]?.takeIf { it > 0.0 }
            ?: SupportedCurrencies.byCode(goal.currencyCode).defaultLkrPerUnit
        val newSavedOriginal = newSavedInLkr / goalCurrencyRate
        savingsGoalDao.update(
            goal.copy(
                savedInLkr = newSavedInLkr,
                savedAmountOriginal = newSavedOriginal
            )
        )
    }

    suspend fun setLanguage(language: AppLanguage) = preferencesRepository.setLanguage(language)

    suspend fun setDisplayCurrency(currencyCode: String) = preferencesRepository.setDisplayCurrency(currencyCode)

    suspend fun setThemePreference(theme: ThemePreference) = preferencesRepository.setThemePreference(theme)

    suspend fun setAutoFetchRates(enabled: Boolean) = preferencesRepository.setAutoFetchRates(enabled)

    suspend fun setReminderSettings(enabled: Boolean, hour: Int, minute: Int) =
        preferencesRepository.setReminderSettings(enabled, hour, minute)

    suspend fun setPredefinedMonthlyBudgetLkr(limitLkr: Double) =
        preferencesRepository.setPredefinedMonthlyBudgetLkr(limitLkr)

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val backup = RupiyalSathaBackup(
            userProfiles = userProfileDao.getAllProfilesOnce(),
            transactions = transactionDao.getAllTransactionsOnce(),
            budgets = budgetDao.getAllBudgetsOnce(),
            recurringRules = recurringRuleDao.getAllRulesOnce(),
            customCategories = customCategoryDao.getAllCustomCategoriesOnce(),
            savingsGoals = savingsGoalDao.getAllGoalsOnce()
        )
        BackupSerializer.toJson(backup)
    }

    suspend fun exportCsv(): String = withContext(Dispatchers.IO) {
        val txs = transactionDao.getAllTransactionsOnce()
        val profilesById = userProfileDao.getAllProfilesOnce().associateBy { it.id }
        BackupSerializer.toCsv(txs, profilesById)
    }

    suspend fun exportProfileBackupJson(profileId: String): ProfileExportPayload = withContext(Dispatchers.IO) {
        val isAll = profileId == ProfileIds.ALL
        val profiles = if (isAll) {
            userProfileDao.getAllProfilesOnce()
        } else {
            userProfileDao.getProfileByIdOnce(profileId)?.let(::listOf) ?: emptyList()
        }
        val transactions = if (isAll) {
            transactionDao.getAllTransactionsOnce()
        } else {
            transactionDao.getTransactionsForProfileOnce(profileId)
        }
        val budgets = if (isAll) {
            budgetDao.getAllBudgetsOnce()
        } else {
            budgetDao.getBudgetsForProfileOnce(profileId)
        }
        val rules = if (isAll) {
            recurringRuleDao.getAllRulesOnce()
        } else {
            recurringRuleDao.getRulesForProfileOnce(profileId)
        }
        val goals = if (isAll) {
            savingsGoalDao.getAllGoalsOnce()
        } else {
            savingsGoalDao.getGoalsForProfileOnce(profileId)
        }
        val backup = RupiyalSathaBackup(
            userProfiles = profiles,
            transactions = transactions,
            budgets = budgets,
            recurringRules = rules,
            customCategories = customCategoryDao.getAllCustomCategoriesOnce(),
            savingsGoals = goals
        )
        val slug = if (isAll) "all_family" else (profiles.firstOrNull()?.name ?: profileId)
        ProfileExportPayload(
            content = BackupSerializer.toJson(backup),
            recordCount = transactions.size,
            profileSlug = slug
        )
    }

    suspend fun exportProfileCsv(profileId: String): ProfileExportPayload = withContext(Dispatchers.IO) {
        val isAll = profileId == ProfileIds.ALL
        val txs = if (isAll) {
            transactionDao.getAllTransactionsOnce()
        } else {
            transactionDao.getTransactionsForProfileOnce(profileId)
        }
        val profilesById = userProfileDao.getAllProfilesOnce().associateBy { it.id }
        val slug = if (isAll) "all_family" else (profilesById[profileId]?.name ?: profileId)
        ProfileExportPayload(
            content = BackupSerializer.toCsv(txs, profilesById),
            recordCount = txs.size,
            profileSlug = slug
        )
    }

    suspend fun restoreBackupJson(json: String, replaceExisting: Boolean = false): Result<Int> = withContext(Dispatchers.IO) {
        val backup = BackupSerializer.fromJson(json)
            ?: return@withContext Result.failure(IllegalArgumentException("Invalid backup file"))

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

        val cleanedTx = if (replaceExisting) backup.transactions else backup.transactions.map { it.copy(id = 0) }
        val cleanedRules = if (replaceExisting) backup.recurringRules else backup.recurringRules.map { it.copy(id = 0) }
        val cleanedGoals = if (replaceExisting) backup.savingsGoals else backup.savingsGoals.map { it.copy(id = 0) }
        if (cleanedTx.isNotEmpty()) transactionDao.insertAll(cleanedTx)
        if (backup.budgets.isNotEmpty()) budgetDao.insertAll(backup.budgets)
        if (cleanedRules.isNotEmpty()) recurringRuleDao.insertAll(cleanedRules)
        if (backup.customCategories.isNotEmpty()) customCategoryDao.insertAll(backup.customCategories)
        if (cleanedGoals.isNotEmpty()) savingsGoalDao.insertAll(cleanedGoals)
        Result.success(cleanedTx.size)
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

    private fun computeNextDueMillis(fromMillis: Long, frequency: RecurringFrequency): Long {
        val cal = Calendar.getInstance().apply { timeInMillis = fromMillis }
        when (frequency) {
            RecurringFrequency.WEEKLY -> cal.add(Calendar.DAY_OF_YEAR, 7)
            RecurringFrequency.MONTHLY -> cal.add(Calendar.MONTH, 1)
            RecurringFrequency.YEARLY -> cal.add(Calendar.YEAR, 1)
        }
        return cal.timeInMillis
    }
}
