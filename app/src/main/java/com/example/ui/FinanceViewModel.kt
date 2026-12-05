package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.BudgetEntity
import com.example.data.local.CustomCategoryEntity
import com.example.data.local.LocalExportStorage
import com.example.data.local.RecurringRuleEntity
import com.example.data.local.RupiyalSathaDatabase
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserProfileEntity
import com.example.data.model.AppLanguage
import com.example.data.model.CategoryCatalog
import com.example.data.model.FamilyRole
import com.example.data.model.FinanceCategory
import com.example.data.model.PaymentMethod
import com.example.data.model.ProfileIds
import com.example.data.model.RecurringFrequency
import com.example.data.model.SupportedCurrencies
import com.example.data.model.ThemePreference
import com.example.data.model.TimeframePeriod
import com.example.data.model.TransactionType
import com.example.data.remote.DailyExchangeRateScheduler
import com.example.data.remote.DailyExchangeRateService
import com.example.data.remote.ExchangeRateApi
import com.example.data.repository.FinanceRepository
import com.example.notifications.BudgetMonitorService
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

data class CategoryBreakdownItem(
    val category: FinanceCategory,
    val totalInLkr: Double,
    val shareFraction: Float,
    val count: Int
)

data class TrendBucket(
    val label: String,
    val expenseInLkr: Double,
    val incomeInLkr: Double
)

enum class BudgetHealthStatus {
    SAFE,
    WARNING,
    EXCEEDED
}

data class BudgetProgressItem(
    val budget: BudgetEntity,
    val category: FinanceCategory?,
    val spentInLkr: Double,
    val limitInLkr: Double,
    val progressFraction: Float,
    val status: BudgetHealthStatus
)

data class FinanceUiState(
    val isLoading: Boolean = true,
    val preferences: UserPreferences = UserPreferences(),
    val userProfiles: List<UserProfileEntity> = emptyList(),
    val activeProfileId: String = ProfileIds.DEFAULT_ME,
    val activeProfile: UserProfileEntity? = null,
    val ratesLkrPerUnit: Map<String, Double> = SupportedCurrencies.all.associate { it.code to it.defaultLkrPerUnit },
    val isSyncingRates: Boolean = false,
    val activeTimeframe: TimeframePeriod = TimeframePeriod.MONTHLY,
    val anchorTimeMillis: Long = System.currentTimeMillis(),
    val periodLabel: String = "",
    val periodTransactions: List<TransactionEntity> = emptyList(),
    val allTransactions: List<TransactionEntity> = emptyList(),
    val filteredLedgerTransactions: List<TransactionEntity> = emptyList(),
    val searchQuery: String = "",
    val ledgerTypeFilter: TransactionType? = null,
    val ledgerCategoryFilter: String? = null,
    val totalIncomeInLkr: Double = 0.0,
    val totalExpenseInLkr: Double = 0.0,
    val netBalanceInLkr: Double = 0.0,
    val savingsRatePercent: Int = 0,
    val dailyAverageExpenseInLkr: Double = 0.0,
    val expenseBreakdown: List<CategoryBreakdownItem> = emptyList(),
    val trendBuckets: List<TrendBucket> = emptyList(),
    val budgetProgress: List<BudgetProgressItem> = emptyList(),
    val alertBudgets: List<BudgetProgressItem> = emptyList(),
    val recurringRules: List<RecurringRuleEntity> = emptyList(),
    val dueRecurringRules: List<RecurringRuleEntity> = emptyList(),
    val customCategories: List<CustomCategoryEntity> = emptyList(),
    val savingsGoals: List<SavingsGoalEntity> = emptyList(),
    val lastLocalExportPath: String? = null
)

sealed class UiEvent {
    data class ShowMessage(val messageKey: MessageKey, val detail: String = "") : UiEvent()
}

enum class MessageKey {
    SAVED,
    DELETED,
    RATES_UPDATED,
    RATES_OFFLINE,
    EXPORT_SUCCESS,
    RESTORE_SUCCESS,
    ACTION_FAILED,
    REMINDER_ENABLED
}

private data class FilterState(
    val timeframe: TimeframePeriod = TimeframePeriod.MONTHLY,
    val anchorMillis: Long = System.currentTimeMillis(),
    val searchQuery: String = "",
    val typeFilter: TransactionType? = null,
    val categoryFilter: String? = null
)

class FinanceViewModel(application: Application) : AndroidViewModel(application) {

    private val database = RupiyalSathaDatabase.getInstance(application)
    private val preferencesRepo = UserPreferencesRepository(application)
    private val repository = FinanceRepository(
        userProfileDao = database.userProfileDao(),
        transactionDao = database.transactionDao(),
        budgetDao = database.budgetDao(),
        recurringRuleDao = database.recurringRuleDao(),
        exchangeRateDao = database.exchangeRateDao(),
        customCategoryDao = database.customCategoryDao(),
        savingsGoalDao = database.savingsGoalDao(),
        preferencesRepository = preferencesRepo,
        exchangeRateApi = ExchangeRateApi.create()
    )

    private val filterState = MutableStateFlow(FilterState())
    private val isSyncingRates = MutableStateFlow(false)
    private val lastLocalExportPath = MutableStateFlow<String?>(null)

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultProfileSeeded()
            repository.ensureDefaultRatesSeeded()
            preferencesRepo.preferences.collect { prefs ->
                val app = getApplication<Application>()
                if (prefs.autoFetchRates) {
                    DailyExchangeRateScheduler.scheduleDailySync(app)
                    if (DailyExchangeRateScheduler.isDailyRefreshDue(prefs.lastRateSyncMillis)) {
                        DailyExchangeRateService.startSync(app, force = false)
                    }
                } else {
                    DailyExchangeRateScheduler.cancelDailySync(app)
                }
                return@collect
            }
        }
    }

    val uiState: StateFlow<FinanceUiState> = combine(
        repository.userProfiles,
        repository.transactions,
        repository.budgets,
        repository.recurringRules,
        repository.customCategories,
        repository.savingsGoals,
        repository.exchangeRatesMap,
        repository.userPreferences,
        filterState,
        isSyncingRates,
        lastLocalExportPath
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val userProfiles = values[0] as List<UserProfileEntity>
        @Suppress("UNCHECKED_CAST")
        val allTransactionsRaw = values[1] as List<TransactionEntity>
        @Suppress("UNCHECKED_CAST")
        val allBudgets = values[2] as List<BudgetEntity>
        @Suppress("UNCHECKED_CAST")
        val allRecurringRules = values[3] as List<RecurringRuleEntity>
        @Suppress("UNCHECKED_CAST")
        val customCategories = values[4] as List<CustomCategoryEntity>
        @Suppress("UNCHECKED_CAST")
        val allSavingsGoals = values[5] as List<SavingsGoalEntity>
        @Suppress("UNCHECKED_CAST")
        val ratesMap = values[6] as Map<String, Double>
        val prefs = values[7] as UserPreferences
        val filter = values[8] as FilterState
        val syncing = values[9] as Boolean
        val exportPath = values[10] as String?

        val resolvedActiveProfileId = when {
            prefs.activeProfileId == ProfileIds.ALL -> ProfileIds.ALL
            userProfiles.any { it.id == prefs.activeProfileId } -> prefs.activeProfileId
            else -> userProfiles.firstOrNull()?.id ?: ProfileIds.DEFAULT_ME
        }
        val isCombinedView = resolvedActiveProfileId == ProfileIds.ALL
        val activeProfile = if (isCombinedView) null else userProfiles.firstOrNull { it.id == resolvedActiveProfileId }

        val scopedTransactions = if (isCombinedView) {
            allTransactionsRaw
        } else {
            allTransactionsRaw.filter { it.profileId == resolvedActiveProfileId }
        }
        val scopedRecurringRules = if (isCombinedView) {
            allRecurringRules
        } else {
            allRecurringRules.filter { it.profileId == resolvedActiveProfileId }
        }
        val scopedSavingsGoals = if (isCombinedView) {
            allSavingsGoals
        } else {
            allSavingsGoals.filter { it.profileId == resolvedActiveProfileId }
        }
        val scopedBudgets = if (isCombinedView) {
            allBudgets
        } else {
            allBudgets.filter { it.profileId == resolvedActiveProfileId }
        }

        val (startMs, endMs, daysInWindow) = computePeriodBounds(filter.timeframe, filter.anchorMillis)
        val periodTransactions = scopedTransactions.filter { it.timestampMillis in startMs until endMs }

        val periodLabel = formatPeriodLabel(filter.timeframe, filter.anchorMillis, prefs.language)

        val totalIncome = periodTransactions
            .filter { it.transactionType == TransactionType.INCOME }
            .sumOf { it.amountInLkr }
        val totalExpense = periodTransactions
            .filter { it.transactionType == TransactionType.EXPENSE }
            .sumOf { it.amountInLkr }
        val netBalance = totalIncome - totalExpense
        val savingsPercent = if (totalIncome > 0.0) {
            (((totalIncome - totalExpense) / totalIncome) * 100.0).toInt().coerceIn(-999, 100)
        } else 0

        val dailyAvg = if (daysInWindow > 0) totalExpense / daysInWindow.toDouble() else 0.0

        val expenseTxs = periodTransactions.filter { it.transactionType == TransactionType.EXPENSE }
        val breakdown = expenseTxs
            .groupBy { it.categoryId }
            .map { (catId, list) ->
                val sum = list.sumOf { it.amountInLkr }
                CategoryBreakdownItem(
                    category = CategoryCatalog.byId(catId, TransactionType.EXPENSE, customCategories),
                    totalInLkr = sum,
                    shareFraction = if (totalExpense > 0.0) (sum / totalExpense).toFloat() else 0f,
                    count = list.size
                )
            }
            .sortedByDescending { it.totalInLkr }

        val trendBuckets = buildTrendBuckets(
            timeframe = filter.timeframe,
            anchorMillis = filter.anchorMillis,
            allTransactions = scopedTransactions,
            periodTransactions = periodTransactions,
            language = prefs.language
        )

        val filteredLedger = periodTransactions.filter { tx ->
            val matchesType = filter.typeFilter == null || tx.transactionType == filter.typeFilter
            val matchesCat = filter.categoryFilter == null || tx.categoryId == filter.categoryFilter
            val query = filter.searchQuery.trim().lowercase(Locale.getDefault())
            val matchesQuery = if (query.isEmpty()) {
                true
            } else {
                val resolved = CategoryCatalog.byId(tx.categoryId, tx.transactionType, customCategories)
                val catLocalized = resolved.displayName(prefs.language).lowercase(Locale.getDefault())
                val catNameEn = resolved.englishName.lowercase(Locale.getDefault())
                val profileName = userProfiles.firstOrNull { it.id == tx.profileId }?.name?.lowercase(Locale.getDefault()) ?: ""
                tx.title.lowercase(Locale.getDefault()).contains(query) ||
                    tx.note.lowercase(Locale.getDefault()).contains(query) ||
                    catLocalized.contains(query) ||
                    catNameEn.contains(query) ||
                    profileName.contains(query)
            }
            matchesType && matchesCat && matchesQuery
        }

        val (monthStart, monthEnd, _) = computePeriodBounds(TimeframePeriod.MONTHLY, filter.anchorMillis)
        val allMonthExpenses = allTransactionsRaw.filter {
            it.timestampMillis in monthStart until monthEnd && it.transactionType == TransactionType.EXPENSE
        }
        val budgetProgress = scopedBudgets.map { budget ->
            val relevantExpenses = if (budget.profileId == ProfileIds.ALL) {
                allMonthExpenses
            } else {
                allMonthExpenses.filter { it.profileId == budget.profileId }
            }
            val spent = if (budget.categoryId == "ALL") {
                relevantExpenses.sumOf { it.amountInLkr }
            } else {
                relevantExpenses.filter { it.categoryId == budget.categoryId }.sumOf { it.amountInLkr }
            }
            val limit = budget.limitInLkr.coerceAtLeast(1.0)
            val fraction = (spent / limit).toFloat()
            val status = when {
                spent >= limit -> BudgetHealthStatus.EXCEEDED
                spent > limit * 0.80 -> BudgetHealthStatus.WARNING
                else -> BudgetHealthStatus.SAFE
            }
            val cat = if (budget.categoryId == "ALL") {
                null
            } else {
                CategoryCatalog.byId(budget.categoryId, TransactionType.EXPENSE, customCategories)
            }
            BudgetProgressItem(
                budget = budget,
                category = cat,
                spentInLkr = spent,
                limitInLkr = limit,
                progressFraction = fraction,
                status = status
            )
        }
        val alerts = budgetProgress.filter { it.status != BudgetHealthStatus.SAFE }

        val now = System.currentTimeMillis()
        val dueRules = scopedRecurringRules.filter { it.isActive && it.nextDueMillis <= now }

        FinanceUiState(
            isLoading = false,
            preferences = prefs,
            userProfiles = userProfiles,
            activeProfileId = resolvedActiveProfileId,
            activeProfile = activeProfile,
            ratesLkrPerUnit = ratesMap,
            isSyncingRates = syncing,
            activeTimeframe = filter.timeframe,
            anchorTimeMillis = filter.anchorMillis,
            periodLabel = periodLabel,
            periodTransactions = periodTransactions,
            allTransactions = scopedTransactions,
            filteredLedgerTransactions = filteredLedger,
            searchQuery = filter.searchQuery,
            ledgerTypeFilter = filter.typeFilter,
            ledgerCategoryFilter = filter.categoryFilter,
            totalIncomeInLkr = totalIncome,
            totalExpenseInLkr = totalExpense,
            netBalanceInLkr = netBalance,
            savingsRatePercent = savingsPercent,
            dailyAverageExpenseInLkr = dailyAvg,
            expenseBreakdown = breakdown,
            trendBuckets = trendBuckets,
            budgetProgress = budgetProgress,
            alertBudgets = alerts,
            recurringRules = scopedRecurringRules,
            dueRecurringRules = dueRules,
            customCategories = customCategories,
            savingsGoals = scopedSavingsGoals,
            lastLocalExportPath = exportPath
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FinanceUiState()
    )

    fun setTimeframe(timeframe: TimeframePeriod) {
        filterState.value = filterState.value.copy(timeframe = timeframe)
    }

    fun stepPeriod(delta: Int) {
        val current = filterState.value
        val cal = Calendar.getInstance().apply { timeInMillis = current.anchorMillis }
        when (current.timeframe) {
            TimeframePeriod.DAILY -> cal.add(Calendar.DAY_OF_YEAR, delta)
            TimeframePeriod.MONTHLY -> cal.add(Calendar.MONTH, delta)
            TimeframePeriod.YEARLY -> cal.add(Calendar.YEAR, delta)
        }
        filterState.value = current.copy(anchorMillis = cal.timeInMillis)
    }

    fun resetToToday() {
        filterState.value = filterState.value.copy(anchorMillis = System.currentTimeMillis())
    }

    fun setSearchQuery(query: String) {
        filterState.value = filterState.value.copy(searchQuery = query)
    }

    fun setLedgerTypeFilter(type: TransactionType?) {
        filterState.value = filterState.value.copy(typeFilter = type, categoryFilter = null)
    }

    fun setLedgerCategoryFilter(categoryId: String?) {
        filterState.value = filterState.value.copy(categoryFilter = categoryId)
    }

    fun clearLedgerFilters() {
        filterState.value = filterState.value.copy(
            searchQuery = "",
            typeFilter = null,
            categoryFilter = null
        )
    }

    fun setActiveProfile(profileId: String) {
        viewModelScope.launch {
            repository.setActiveProfileId(profileId)
            BudgetMonitorService.checkProfileBudget(getApplication(), profileId)
        }
    }

    fun saveUserProfile(
        existingId: String? = null,
        name: String,
        role: FamilyRole,
        colorHex: Long
    ) {
        viewModelScope.launch {
            val cleaned = name.trim()
            if (cleaned.isEmpty()) return@launch
            val id = existingId ?: "prof_${UUID.randomUUID().toString().take(8)}"
            repository.upsertUserProfile(
                UserProfileEntity(
                    id = id,
                    name = cleaned,
                    roleKey = role.key,
                    colorHex = colorHex
                )
            )
            if (existingId == null) {
                repository.setActiveProfileId(id)
            }
            _events.emit(UiEvent.ShowMessage(MessageKey.SAVED))
        }
    }

    fun deleteUserProfile(profileId: String) {
        viewModelScope.launch {
            if (profileId == ProfileIds.DEFAULT_ME) return@launch
            repository.deleteUserProfile(profileId)
            if (uiState.value.activeProfileId == profileId) {
                repository.setActiveProfileId(ProfileIds.DEFAULT_ME)
            }
            _events.emit(UiEvent.ShowMessage(MessageKey.DELETED))
        }
    }

    private fun defaultMutationProfileId(): String {
        val active = uiState.value.activeProfileId
        return if (active == ProfileIds.ALL) ProfileIds.DEFAULT_ME else active
    }

    fun saveTransaction(
        existingId: Long = 0L,
        title: String,
        originalAmount: Double,
        currencyCode: String,
        type: TransactionType,
        categoryId: String,
        paymentMethod: PaymentMethod,
        timestampMillis: Long,
        note: String,
        profileId: String = defaultMutationProfileId()
    ) {
        viewModelScope.launch {
            val currentRates = uiState.value.ratesLkrPerUnit
            val lkrAmount = SupportedCurrencies.convertToLkr(originalAmount, currencyCode, currentRates)
            val resolvedProfileId = if (profileId == ProfileIds.ALL) ProfileIds.DEFAULT_ME else profileId
            val entity = TransactionEntity(
                id = existingId,
                title = title.trim(),
                amountOriginal = originalAmount,
                currencyCode = currencyCode,
                amountInLkr = lkrAmount,
                type = type.name,
                categoryId = categoryId,
                paymentMethod = paymentMethod.id,
                note = note.trim(),
                timestampMillis = timestampMillis,
                profileId = resolvedProfileId
            )
            repository.addOrUpdateTransaction(entity)
            if (type == TransactionType.EXPENSE) {
                BudgetMonitorService.checkProfileBudget(
                    context = getApplication(),
                    profileId = resolvedProfileId,
                    anchorMillis = timestampMillis
                )
            }
            _events.emit(UiEvent.ShowMessage(MessageKey.SAVED))
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
            _events.emit(UiEvent.ShowMessage(MessageKey.DELETED))
        }
    }

    fun addCustomCategory(name: String, type: TransactionType): String {
        val cleaned = name.trim()
        val id = "custom_${UUID.randomUUID().toString().take(8)}"
        val palette = listOf(0xFF0E9F6E, 0xFF1D4ED8, 0xFFD97706, 0xFF7C3AED, 0xFF0284C7, 0xFFDB2777)
        val colorHex = palette[cleaned.hashCode().let { kotlin.math.abs(it) } % palette.size]
        viewModelScope.launch {
            repository.upsertCustomCategory(
                CustomCategoryEntity(
                    id = id,
                    name = cleaned,
                    type = type.name,
                    colorHex = colorHex
                )
            )
            _events.emit(UiEvent.ShowMessage(MessageKey.SAVED))
        }
        return id
    }

    fun deleteCustomCategory(id: String) {
        viewModelScope.launch {
            repository.deleteCustomCategory(id)
            _events.emit(UiEvent.ShowMessage(MessageKey.DELETED))
        }
    }

    fun saveBudget(
        categoryId: String,
        limitAmountOriginal: Double,
        currencyCode: String,
        profileId: String = uiState.value.activeProfileId
    ) {
        viewModelScope.launch {
            val lkrLimit = SupportedCurrencies.convertToLkr(
                limitAmountOriginal,
                currencyCode,
                uiState.value.ratesLkrPerUnit
            )
            repository.upsertBudget(
                BudgetEntity(
                    categoryId = categoryId,
                    limitAmountOriginal = limitAmountOriginal,
                    currencyCode = currencyCode,
                    limitInLkr = lkrLimit,
                    profileId = profileId
                )
            )
            BudgetMonitorService.checkProfileBudget(
                context = getApplication(),
                profileId = profileId
            )
            _events.emit(UiEvent.ShowMessage(MessageKey.SAVED))
        }
    }

    fun savePredefinedMonthlyBudget(limitAmountOriginal: Double, currencyCode: String) {
        viewModelScope.launch {
            val lkrLimit = SupportedCurrencies.convertToLkr(
                limitAmountOriginal,
                currencyCode,
                uiState.value.ratesLkrPerUnit
            )
            if (lkrLimit > 0.0) {
                repository.setPredefinedMonthlyBudgetLkr(lkrLimit)
                BudgetMonitorService.checkProfileBudget(
                    context = getApplication(),
                    profileId = uiState.value.activeProfileId
                )
                _events.emit(UiEvent.ShowMessage(MessageKey.SAVED))
            }
        }
    }

    fun checkActiveProfileBudgetAlertNow() {
        BudgetMonitorService.checkProfileBudget(
            context = getApplication(),
            profileId = uiState.value.activeProfileId,
            forceNotify = true
        )
    }

    fun deleteBudget(profileId: String, categoryId: String) {
        viewModelScope.launch {
            repository.deleteBudget(profileId, categoryId)
            _events.emit(UiEvent.ShowMessage(MessageKey.DELETED))
        }
    }

    fun saveRecurringRule(
        existingId: Long = 0L,
        title: String,
        originalAmount: Double,
        currencyCode: String,
        type: TransactionType,
        categoryId: String,
        paymentMethod: PaymentMethod,
        frequency: RecurringFrequency,
        nextDueMillis: Long,
        isActive: Boolean,
        note: String,
        profileId: String = defaultMutationProfileId()
    ) {
        viewModelScope.launch {
            val lkrAmount = SupportedCurrencies.convertToLkr(
                originalAmount,
                currencyCode,
                uiState.value.ratesLkrPerUnit
            )
            val resolvedProfileId = if (profileId == ProfileIds.ALL) ProfileIds.DEFAULT_ME else profileId
            repository.addOrUpdateRecurringRule(
                RecurringRuleEntity(
                    id = existingId,
                    title = title.trim(),
                    amountOriginal = originalAmount,
                    currencyCode = currencyCode,
                    amountInLkr = lkrAmount,
                    type = type.name,
                    categoryId = categoryId,
                    paymentMethod = paymentMethod.id,
                    frequency = frequency.name,
                    nextDueMillis = nextDueMillis,
                    isActive = isActive,
                    note = note.trim(),
                    profileId = resolvedProfileId
                )
            )
            _events.emit(UiEvent.ShowMessage(MessageKey.SAVED))
        }
    }

    fun toggleRecurringRuleActive(rule: RecurringRuleEntity) {
        viewModelScope.launch {
            repository.addOrUpdateRecurringRule(rule.copy(isActive = !rule.isActive))
        }
    }

    fun deleteRecurringRule(id: Long) {
        viewModelScope.launch {
            repository.deleteRecurringRule(id)
            _events.emit(UiEvent.ShowMessage(MessageKey.DELETED))
        }
    }

    fun logRecurringNow(rule: RecurringRuleEntity) {
        viewModelScope.launch {
            repository.logRecurringRuleNow(rule, uiState.value.ratesLkrPerUnit)
            if (rule.transactionType == TransactionType.EXPENSE) {
                BudgetMonitorService.checkProfileBudget(
                    context = getApplication(),
                    profileId = rule.profileId
                )
            }
            _events.emit(UiEvent.ShowMessage(MessageKey.SAVED))
        }
    }

    fun saveSavingsGoal(
        existingId: Long = 0L,
        title: String,
        targetAmountOriginal: Double,
        savedAmountOriginal: Double,
        currencyCode: String,
        reminderEnabled: Boolean,
        note: String,
        profileId: String = defaultMutationProfileId()
    ) {
        viewModelScope.launch {
            val rates = uiState.value.ratesLkrPerUnit
            val targetLkr = SupportedCurrencies.convertToLkr(targetAmountOriginal, currencyCode, rates)
            val savedLkr = SupportedCurrencies.convertToLkr(savedAmountOriginal, currencyCode, rates)
            val resolvedProfileId = if (profileId == ProfileIds.ALL) ProfileIds.DEFAULT_ME else profileId
            repository.addOrUpdateSavingsGoal(
                SavingsGoalEntity(
                    id = existingId,
                    title = title.trim(),
                    targetAmountOriginal = targetAmountOriginal,
                    savedAmountOriginal = savedAmountOriginal,
                    currencyCode = currencyCode,
                    targetInLkr = targetLkr,
                    savedInLkr = savedLkr,
                    reminderEnabled = reminderEnabled,
                    note = note.trim(),
                    profileId = resolvedProfileId
                )
            )
            _events.emit(UiEvent.ShowMessage(MessageKey.SAVED))
        }
    }

    fun contributeToSavingsGoal(goal: SavingsGoalEntity, amountOriginal: Double, currencyCode: String) {
        viewModelScope.launch {
            repository.addContributionToGoal(goal, amountOriginal, currencyCode, uiState.value.ratesLkrPerUnit)
            _events.emit(UiEvent.ShowMessage(MessageKey.SAVED))
        }
    }

    fun deleteSavingsGoal(id: Long) {
        viewModelScope.launch {
            repository.deleteSavingsGoal(id)
            _events.emit(UiEvent.ShowMessage(MessageKey.DELETED))
        }
    }

    fun updateReminderSettings(enabled: Boolean, hour: Int, minute: Int, reminderTitle: String, reminderBody: String) {
        viewModelScope.launch {
            repository.setReminderSettings(enabled, hour, minute)
            val appContext = getApplication<Application>()
            if (enabled) {
                ReminderScheduler.scheduleDailyReminder(appContext, hour, minute, reminderTitle, reminderBody)
                ReminderScheduler.showNotificationNow(appContext, reminderTitle, reminderBody)
                _events.emit(UiEvent.ShowMessage(MessageKey.REMINDER_ENABLED))
            } else {
                ReminderScheduler.cancelDailyReminder(appContext)
                _events.emit(UiEvent.ShowMessage(MessageKey.SAVED))
            }
        }
    }

    fun sendTestReminder(title: String, body: String) {
        val appContext = getApplication<Application>()
        ReminderScheduler.showNotificationNow(appContext, title, body, notificationId = 1002)
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun setDisplayCurrency(code: String) {
        viewModelScope.launch { repository.setDisplayCurrency(code) }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch { repository.setThemePreference(theme) }
    }

    fun setAutoFetchRates(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAutoFetchRates(enabled)
            val app = getApplication<Application>()
            if (enabled) {
                DailyExchangeRateScheduler.scheduleDailySync(app)
                DailyExchangeRateService.startSync(app, force = true)
            } else {
                DailyExchangeRateScheduler.cancelDailySync(app)
            }
        }
    }

    fun syncRatesNow() {
        viewModelScope.launch { syncRatesInternal(showToast = true) }
    }

    fun saveCustomRate(currencyCode: String, lkrPerUnit: Double) {
        viewModelScope.launch {
            repository.saveCustomRate(currencyCode, lkrPerUnit)
            _events.emit(UiEvent.ShowMessage(MessageKey.SAVED))
        }
    }

    private suspend fun syncRatesInternal(showToast: Boolean) {
        if (isSyncingRates.value) return
        isSyncingRates.value = true
        val ok = repository.syncLiveExchangeRates()
        isSyncingRates.value = false
        if (showToast) {
            _events.emit(UiEvent.ShowMessage(if (ok) MessageKey.RATES_UPDATED else MessageKey.RATES_OFFLINE))
        }
    }

    suspend fun buildCsvExport(): String =
        repository.exportProfileCsv(uiState.value.activeProfileId).content

    suspend fun buildJsonBackup(): String =
        repository.exportProfileBackupJson(uiState.value.activeProfileId).content

    fun buildExportFileName(extension: String): String {
        val slug = uiState.value.activeProfile?.name
            ?: if (uiState.value.activeProfileId == ProfileIds.ALL) "all_family" else uiState.value.activeProfileId
        return LocalExportStorage.buildExportFileName(slug, extension)
    }

    fun exportProfileCsvToDeviceFolder() {
        viewModelScope.launch {
            val payload = repository.exportProfileCsv(uiState.value.activeProfileId)
            val fileName = LocalExportStorage.buildExportFileName(payload.profileSlug, "csv")
            val result = LocalExportStorage.saveToLocalDeviceFolder(
                context = getApplication(),
                fileName = fileName,
                mimeType = "text/csv",
                content = payload.content,
                recordCount = payload.recordCount
            )
            result.onSuccess { exported ->
                lastLocalExportPath.value = exported.folderDisplayPath
                _events.emit(UiEvent.ShowMessage(MessageKey.EXPORT_SUCCESS, exported.folderDisplayPath))
            }.onFailure {
                _events.emit(UiEvent.ShowMessage(MessageKey.ACTION_FAILED))
            }
        }
    }

    fun exportProfileJsonToDeviceFolder() {
        viewModelScope.launch {
            val payload = repository.exportProfileBackupJson(uiState.value.activeProfileId)
            val fileName = LocalExportStorage.buildExportFileName(payload.profileSlug, "json")
            val result = LocalExportStorage.saveToLocalDeviceFolder(
                context = getApplication(),
                fileName = fileName,
                mimeType = "application/json",
                content = payload.content,
                recordCount = payload.recordCount
            )
            result.onSuccess { exported ->
                lastLocalExportPath.value = exported.folderDisplayPath
                _events.emit(UiEvent.ShowMessage(MessageKey.EXPORT_SUCCESS, exported.folderDisplayPath))
            }.onFailure {
                _events.emit(UiEvent.ShowMessage(MessageKey.ACTION_FAILED))
            }
        }
    }

    fun notifyExportSuccess() {
        viewModelScope.launch { _events.emit(UiEvent.ShowMessage(MessageKey.EXPORT_SUCCESS)) }
    }

    fun notifyActionFailed() {
        viewModelScope.launch { _events.emit(UiEvent.ShowMessage(MessageKey.ACTION_FAILED)) }
    }

    fun restoreBackupFromJson(json: String) {
        viewModelScope.launch {
            val result = repository.restoreBackupJson(json, replaceExisting = false)
            if (result.isSuccess) {
                _events.emit(UiEvent.ShowMessage(MessageKey.RESTORE_SUCCESS))
            } else {
                _events.emit(UiEvent.ShowMessage(MessageKey.ACTION_FAILED))
            }
        }
    }

    fun clearAllLocalData() {
        viewModelScope.launch {
            repository.clearAllLocalData()
            _events.emit(UiEvent.ShowMessage(MessageKey.DELETED))
        }
    }

    private fun computePeriodBounds(timeframe: TimeframePeriod, anchorMillis: Long): Triple<Long, Long, Int> {
        val start = Calendar.getInstance().apply {
            timeInMillis = anchorMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val end = Calendar.getInstance().apply { timeInMillis = start.timeInMillis }
        val days: Int
        when (timeframe) {
            TimeframePeriod.DAILY -> {
                end.add(Calendar.DAY_OF_YEAR, 1)
                days = 1
            }
            TimeframePeriod.MONTHLY -> {
                start.set(Calendar.DAY_OF_MONTH, 1)
                end.timeInMillis = start.timeInMillis
                end.add(Calendar.MONTH, 1)
                days = start.getActualMaximum(Calendar.DAY_OF_MONTH)
            }
            TimeframePeriod.YEARLY -> {
                start.set(Calendar.MONTH, Calendar.JANUARY)
                start.set(Calendar.DAY_OF_MONTH, 1)
                end.timeInMillis = start.timeInMillis
                end.add(Calendar.YEAR, 1)
                days = start.getActualMaximum(Calendar.DAY_OF_YEAR)
            }
        }
        return Triple(start.timeInMillis, end.timeInMillis, days)
    }

    private fun localeForLanguage(language: AppLanguage): Locale = when (language) {
        AppLanguage.ENGLISH -> Locale.US
        AppLanguage.SINHALA -> Locale("si", "LK")
        AppLanguage.TAMIL -> Locale("ta", "LK")
        AppLanguage.FRENCH -> Locale.FRENCH
        AppLanguage.GERMAN -> Locale.GERMAN
        AppLanguage.SPANISH -> Locale("es")
        AppLanguage.ITALIAN -> Locale.ITALIAN
        AppLanguage.ARABIC -> Locale("ar")
        AppLanguage.JAPANESE -> Locale.JAPANESE
    }

    private fun formatPeriodLabel(timeframe: TimeframePeriod, anchorMillis: Long, language: AppLanguage): String {
        val locale = localeForLanguage(language)
        return when (timeframe) {
            TimeframePeriod.DAILY -> SimpleDateFormat("EEE, dd MMM yyyy", locale).format(Date(anchorMillis))
            TimeframePeriod.MONTHLY -> SimpleDateFormat("MMMM yyyy", locale).format(Date(anchorMillis))
            TimeframePeriod.YEARLY -> SimpleDateFormat("yyyy", locale).format(Date(anchorMillis))
        }
    }

    private fun buildTrendBuckets(
        timeframe: TimeframePeriod,
        anchorMillis: Long,
        allTransactions: List<TransactionEntity>,
        periodTransactions: List<TransactionEntity>,
        language: AppLanguage
    ): List<TrendBucket> {
        val cal = Calendar.getInstance()
        val locale = localeForLanguage(language)
        return when (timeframe) {
            TimeframePeriod.DAILY -> {
                val dayFmt = SimpleDateFormat("EEE", locale)
                (6 downTo 0).map { offset ->
                    val dStart = Calendar.getInstance().apply {
                        timeInMillis = anchorMillis
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                        add(Calendar.DAY_OF_YEAR, -offset)
                    }
                    val dEnd = dStart.timeInMillis + 24L * 60L * 60L * 1000L
                    val dayTxs = allTransactions.filter { it.timestampMillis in dStart.timeInMillis until dEnd }
                    TrendBucket(
                        label = dayFmt.format(Date(dStart.timeInMillis)),
                        expenseInLkr = dayTxs.filter { it.transactionType == TransactionType.EXPENSE }.sumOf { it.amountInLkr },
                        incomeInLkr = dayTxs.filter { it.transactionType == TransactionType.INCOME }.sumOf { it.amountInLkr }
                    )
                }
            }
            TimeframePeriod.MONTHLY -> {
                val weekBuckets = Array(5) { mutableListOf<TransactionEntity>() }
                periodTransactions.forEach { tx ->
                    cal.timeInMillis = tx.timestampMillis
                    val day = cal.get(Calendar.DAY_OF_MONTH)
                    val idx = ((day - 1) / 7).coerceIn(0, 4)
                    weekBuckets[idx].add(tx)
                }
                val prefix = when (language) {
                    AppLanguage.SINHALA -> "ස"
                    AppLanguage.FRENCH -> "S"
                    AppLanguage.ITALIAN -> "S"
                    AppLanguage.SPANISH -> "S"
                    AppLanguage.JAPANESE -> "W"
                    else -> "W"
                }
                weekBuckets.mapIndexed { index, list ->
                    TrendBucket(
                        label = "$prefix${index + 1}",
                        expenseInLkr = list.filter { it.transactionType == TransactionType.EXPENSE }.sumOf { it.amountInLkr },
                        incomeInLkr = list.filter { it.transactionType == TransactionType.INCOME }.sumOf { it.amountInLkr }
                    )
                }
            }
            TimeframePeriod.YEARLY -> {
                val monthFmt = SimpleDateFormat("MMM", locale)
                (0..11).map { monthIdx ->
                    val mTxs = periodTransactions.filter { tx ->
                        cal.timeInMillis = tx.timestampMillis
                        cal.get(Calendar.MONTH) == monthIdx
                    }
                    cal.set(Calendar.MONTH, monthIdx)
                    cal.set(Calendar.DAY_OF_MONTH, 1)
                    TrendBucket(
                        label = monthFmt.format(cal.time).take(2),
                        expenseInLkr = mTxs.filter { it.transactionType == TransactionType.EXPENSE }.sumOf { it.amountInLkr },
                        incomeInLkr = mTxs.filter { it.transactionType == TransactionType.INCOME }.sumOf { it.amountInLkr }
                    )
                }
            }
        }
    }
}
