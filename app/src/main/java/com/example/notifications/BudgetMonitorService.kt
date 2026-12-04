package com.example.notifications

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import com.example.data.local.BudgetEntity
import com.example.data.local.RupiyalSathaDatabase
import com.example.data.local.TransactionEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.CategoryCatalog
import com.example.data.model.ProfileIds
import com.example.data.model.SupportedCurrencies
import com.example.data.model.TransactionType
import com.example.ui.i18n.stringsFor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

enum class ThresholdTier {
    SAFE,
    WARNING_80,
    EXCEEDED_100
}

data class BudgetThresholdAlert(
    val profileId: String,
    val categoryId: String,
    val spentInLkr: Double,
    val limitInLkr: Double,
    val ratio: Double,
    val tier: ThresholdTier
) {
    val percent: Int
        get() = (ratio * 100.0).toInt().coerceAtLeast(0)
}

object BudgetThresholdEvaluator {
    const val WARNING_THRESHOLD_RATIO = 0.80

    fun currentMonthBoundsMillis(anchorMillis: Long = System.currentTimeMillis()): Pair<Long, Long> {
        val start = Calendar.getInstance().apply {
            timeInMillis = anchorMillis
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val end = Calendar.getInstance().apply {
            timeInMillis = start.timeInMillis
            add(Calendar.MONTH, 1)
        }
        return start.timeInMillis to end.timeInMillis
    }

    /**
     * Compares monthly expense totals of [profileId] against explicit Room budget limits
     * and the predefined overall monthly limit fallback when no "ALL" budget exists.
     * Triggers WARNING_80 strictly when spending exceeds 80% (> 0.80 * limit),
     * and EXCEEDED_100 when spending reaches or exceeds 100% (>= limit).
     */
    fun evaluateMonthlyBudgetThreshold(
        profileId: String,
        monthExpenses: List<TransactionEntity>,
        profileBudgets: List<BudgetEntity>,
        predefinedOverallLimitLkr: Double = UserPreferences.DEFAULT_PREDEFINED_MONTHLY_BUDGET_LKR
    ): List<BudgetThresholdAlert> {
        val relevantExpenses = monthExpenses.filter { tx ->
            tx.transactionType == TransactionType.EXPENSE &&
                (profileId == ProfileIds.ALL || tx.profileId == profileId)
        }

        val effectiveLimits = linkedMapOf<String, Double>()
        profileBudgets
            .filter { it.profileId == profileId && it.limitInLkr > 0.0 }
            .forEach { budget ->
                effectiveLimits[budget.categoryId] = budget.limitInLkr
            }

        if (!effectiveLimits.containsKey("ALL") && predefinedOverallLimitLkr > 0.0) {
            effectiveLimits["ALL"] = predefinedOverallLimitLkr
        }

        val totalMonthlyExpense = relevantExpenses.sumOf { it.amountInLkr }

        return effectiveLimits.map { (categoryId, limitInLkr) ->
            val spent = if (categoryId == "ALL") {
                totalMonthlyExpense
            } else {
                relevantExpenses
                    .filter { it.categoryId == categoryId }
                    .sumOf { it.amountInLkr }
            }
            val ratio = spent / limitInLkr
            val tier = when {
                spent >= limitInLkr -> ThresholdTier.EXCEEDED_100
                spent > limitInLkr * WARNING_THRESHOLD_RATIO -> ThresholdTier.WARNING_80
                else -> ThresholdTier.SAFE
            }
            BudgetThresholdAlert(
                profileId = profileId,
                categoryId = categoryId,
                spentInLkr = spent,
                limitInLkr = limitInLkr,
                ratio = ratio,
                tier = tier
            )
        }
    }
}

/**
 * Local Android Service that compares the selected profile's monthly expense total
 * fetched from Room against the predefined budget limit and posts a local notification
 * whenever spending exceeds 80% of the threshold.
 */
class BudgetMonitorService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val profileId = intent?.getStringExtra(EXTRA_PROFILE_ID) ?: ProfileIds.DEFAULT_ME
        val anchorMillis = intent?.getLongExtra(EXTRA_ANCHOR_MILLIS, System.currentTimeMillis())
            ?: System.currentTimeMillis()
        val forceNotify = intent?.getBooleanExtra(EXTRA_FORCE_NOTIFY, false) ?: false

        serviceScope.launch {
            runCatching {
                evaluateAndNotify(
                    context = applicationContext,
                    profileId = profileId,
                    anchorMillis = anchorMillis,
                    forceNotify = forceNotify
                )
            }
            stopSelfResult(startId)
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_PROFILE_ID = "extra_profile_id"
        private const val EXTRA_ANCHOR_MILLIS = "extra_anchor_millis"
        private const val EXTRA_FORCE_NOTIFY = "extra_force_notify"
        private const val PREFS_ALERT_STATE = "rupiyal_satha_budget_alert_state"
        private const val BUDGET_NOTIFICATION_BASE_ID = 4100

        fun checkProfileBudget(
            context: Context,
            profileId: String,
            anchorMillis: Long = System.currentTimeMillis(),
            forceNotify: Boolean = false
        ) {
            val appContext = context.applicationContext
            val intent = Intent(appContext, BudgetMonitorService::class.java).apply {
                putExtra(EXTRA_PROFILE_ID, profileId)
                putExtra(EXTRA_ANCHOR_MILLIS, anchorMillis)
                putExtra(EXTRA_FORCE_NOTIFY, forceNotify)
            }
            val started = runCatching {
                appContext.startService(intent)
                true
            }.getOrDefault(false)

            if (!started) {
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    runCatching {
                        evaluateAndNotify(
                            context = appContext,
                            profileId = profileId,
                            anchorMillis = anchorMillis,
                            forceNotify = forceNotify
                        )
                    }
                }
            }
        }

        suspend fun evaluateAndNotify(
            context: Context,
            profileId: String,
            anchorMillis: Long = System.currentTimeMillis(),
            forceNotify: Boolean = false
        ): List<BudgetThresholdAlert> {
            val db = RupiyalSathaDatabase.getInstance(context)
            val prefs = UserPreferencesRepository(context).preferences.first()
            val (monthStart, monthEnd) = BudgetThresholdEvaluator.currentMonthBoundsMillis(anchorMillis)

            val monthExpenses = if (profileId == ProfileIds.ALL) {
                db.transactionDao().getMonthlyExpensesAllOnce(monthStart, monthEnd)
            } else {
                db.transactionDao().getMonthlyExpensesForProfileOnce(profileId, monthStart, monthEnd)
            }
            val profileBudgets = db.budgetDao().getBudgetsForProfileOnce(profileId)
            val customCategories = db.customCategoryDao().getAllCustomCategoriesOnce()
            val ratesMap = buildRatesMap(db)

            val evaluations = BudgetThresholdEvaluator.evaluateMonthlyBudgetThreshold(
                profileId = profileId,
                monthExpenses = monthExpenses,
                profileBudgets = profileBudgets,
                predefinedOverallLimitLkr = prefs.predefinedMonthlyBudgetLkr
            )

            val strings = stringsFor(prefs.language)
            val profileLabel = if (profileId == ProfileIds.ALL) {
                strings.allFamilyLabel
            } else {
                val entity = db.userProfileDao().getProfileByIdOnce(profileId)
                if (entity == null || entity.id == ProfileIds.DEFAULT_ME && entity.name == "Me") {
                    strings.roleLabel(com.example.data.model.FamilyRole.ME)
                } else {
                    entity.name
                }
            }

            val monthKey = SimpleDateFormat("yyyy-MM", Locale.US).format(Date(anchorMillis))
            val alertPrefs = context.getSharedPreferences(PREFS_ALERT_STATE, Context.MODE_PRIVATE)
            val editor = alertPrefs.edit()

            evaluations.forEach { alert ->
                val stateKey = "${monthKey}_${alert.profileId}_${alert.categoryId}"
                if (alert.tier == ThresholdTier.SAFE) {
                    editor.remove(stateKey)
                } else {
                    val lastTierOrdinal = alertPrefs.getInt(stateKey, ThresholdTier.SAFE.ordinal)
                    if (forceNotify || alert.tier.ordinal > lastTierOrdinal) {
                        val catLabel = if (alert.categoryId == "ALL") {
                            strings.overallMonthlyBudget
                        } else {
                            CategoryCatalog
                                .byId(alert.categoryId, TransactionType.EXPENSE, customCategories)
                                .displayName(strings.language)
                        }
                        val spentFormatted = SupportedCurrencies.formatAmount(
                            amountInLkr = alert.spentInLkr,
                            targetCurrencyCode = prefs.displayCurrency,
                            ratesLkrPerUnit = ratesMap,
                            language = prefs.language
                        )
                        val limitFormatted = SupportedCurrencies.formatAmount(
                            amountInLkr = alert.limitInLkr,
                            targetCurrencyCode = prefs.displayCurrency,
                            ratesLkrPerUnit = ratesMap,
                            language = prefs.language
                        )
                        val title = strings.budgetAlertNotificationTitleTemplate
                            .replace("{profile}", profileLabel)
                        val template = if (alert.tier == ThresholdTier.EXCEEDED_100) {
                            strings.budgetAlertExceededBodyTemplate
                        } else {
                            strings.budgetAlertWarningBodyTemplate
                        }
                        val body = template
                            .replace("{cat}", catLabel)
                            .replace("{pct}", alert.percent.toString())
                            .replace("{spent}", spentFormatted)
                            .replace("{limit}", limitFormatted)

                        val notificationId = BUDGET_NOTIFICATION_BASE_ID +
                            (abs("${alert.profileId}_${alert.categoryId}".hashCode()) % 500)
                        ReminderScheduler.showBudgetAlertNotification(
                            context = context,
                            title = title,
                            body = body,
                            notificationId = notificationId
                        )
                        editor.putInt(stateKey, alert.tier.ordinal)
                    }
                }
            }
            editor.apply()
            return evaluations
        }

        private suspend fun buildRatesMap(db: RupiyalSathaDatabase): Map<String, Double> {
            val map = SupportedCurrencies.all.associate { it.code to it.defaultLkrPerUnit }.toMutableMap()
            db.exchangeRateDao().getAllRatesOnce().forEach { entity ->
                if (entity.lkrPerUnit > 0.0) {
                    map[entity.currencyCode] = entity.lkrPerUnit
                }
            }
            map["LKR"] = 1.0
            return map
        }
    }
}
