package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.RecurringRuleEntity
import com.example.data.local.SavingsGoalEntity
import com.example.data.model.CategoryCatalog
import com.example.data.model.PaymentMethod
import com.example.data.model.ProfileIds
import com.example.data.model.RecurringFrequency
import com.example.data.model.SupportedCurrencies
import com.example.data.model.TransactionType
import com.example.notifications.ReminderScheduler
import com.example.ui.BudgetHealthStatus
import com.example.ui.FinanceUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ProfileBadgePill
import com.example.ui.components.localizedDisplayName
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalFinanceColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PlanScreen(
    uiState: FinanceUiState,
    onSaveBudget: (categoryId: String, amountOriginal: Double, currencyCode: String, profileId: String) -> Unit,
    onDeleteBudget: (profileId: String, categoryId: String) -> Unit,
    onSaveRecurringRule: (
        existingId: Long,
        title: String,
        amountOriginal: Double,
        currencyCode: String,
        type: TransactionType,
        categoryId: String,
        paymentMethod: PaymentMethod,
        frequency: RecurringFrequency,
        nextDueMillis: Long,
        isActive: Boolean,
        note: String,
        profileId: String
    ) -> Unit,
    onToggleRecurringActive: (RecurringRuleEntity) -> Unit,
    onDeleteRecurringRule: (Long) -> Unit,
    onLogRecurringNow: (RecurringRuleEntity) -> Unit,
    onSaveSavingsGoal: (
        existingId: Long,
        title: String,
        targetAmountOriginal: Double,
        savedAmountOriginal: Double,
        currencyCode: String,
        reminderEnabled: Boolean,
        note: String,
        profileId: String
    ) -> Unit,
    onContributeToSavingsGoal: (goal: SavingsGoalEntity, amountOriginal: Double, currencyCode: String) -> Unit,
    onDeleteSavingsGoal: (Long) -> Unit,
    onToggleDailyReminder: (enabled: Boolean, hour: Int, minute: Int, title: String, body: String) -> Unit,
    onSendTestReminder: (title: String, body: String) -> Unit,
    onPermissionNeeded: (String) -> Unit,
    onSavePredefinedBudget: (amountOriginal: Double, currencyCode: String) -> Unit,
    onCheckBudgetAlertsNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val financeColors = LocalFinanceColors.current
    val displayCurrency = uiState.preferences.displayCurrency
    val rates = uiState.ratesLkrPerUnit

    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Budgets, 1 = Save Up, 2 = Recurring
    var showBudgetDialog by remember { mutableStateOf(false) }
    var editingRecurring by remember { mutableStateOf<RecurringRuleEntity?>(null) }
    var showRecurringDialog by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var contributingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }

    val budgetAlertPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onCheckBudgetAlertsNow()
        } else {
            onPermissionNeeded(strings.permissionNeededMsg)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        strings.budgetsTitle,
                        strings.saveUpTab,
                        strings.recurringBillsTitle
                    ).forEachIndexed { idx, title ->
                        val selected = selectedTab == idx
                        Surface(
                            onClick = { selectedTab = idx },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("plan_tab_$idx")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> {
                item {
                    val hasExplicitOverallBudget = uiState.budgetProgress.any { it.budget.categoryId == "ALL" }
                    val activeLimitLkr = uiState.budgetProgress
                        .firstOrNull { it.budget.categoryId == "ALL" }
                        ?.limitInLkr
                        ?: uiState.preferences.predefinedMonthlyBudgetLkr
                    val currentMonthExpensesLkr = remember(uiState.allTransactions) {
                        val (mStart, mEnd) = com.example.notifications.BudgetThresholdEvaluator.currentMonthBoundsMillis()
                        uiState.allTransactions
                            .filter { it.transactionType == TransactionType.EXPENSE && it.timestampMillis in mStart until mEnd }
                            .sumOf { it.amountInLkr }
                    }
                    val ratio = (currentMonthExpensesLkr / activeLimitLkr.coerceAtLeast(1.0)).toFloat()
                    val thresholdExceeded = currentMonthExpensesLkr > activeLimitLkr * 0.80
                    val thresholdColor = when {
                        currentMonthExpensesLkr >= activeLimitLkr -> financeColors.expense
                        thresholdExceeded -> financeColors.warning
                        else -> financeColors.income
                    }
                    val spentFormatted = SupportedCurrencies.formatAmount(currentMonthExpensesLkr, displayCurrency, rates, strings.language)
                    val limitFormatted = SupportedCurrencies.formatAmount(activeLimitLkr, displayCurrency, rates, strings.language)

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        border = BorderStroke(1.dp, thresholdColor.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsActive,
                                        contentDescription = null,
                                        tint = thresholdColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = if (hasExplicitOverallBudget) strings.overallMonthlyBudget else strings.defaultBudgetThresholdLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                Text(
                                    text = "${(ratio * 100f).toInt()}%",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = thresholdColor
                                )
                            }
                            LinearProgressIndicator(
                                progress = { ratio.coerceIn(0f, 1f) },
                                color = thresholdColor,
                                trackColor = thresholdColor.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$spentFormatted / $limitFormatted",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.9f)
                                )
                                OutlinedButton(
                                    onClick = {
                                        if (ReminderScheduler.hasNotificationPermission(context) ||
                                            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                                        ) {
                                            onCheckBudgetAlertsNow()
                                        } else {
                                            budgetAlertPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("check_budget_alert_button")
                                ) {
                                    Text(strings.checkBudgetAlertsAction, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = { showBudgetDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_budget_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.setBudget)
                    }
                }

                if (uiState.budgetProgress.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Savings,
                            title = strings.budgetsTitle,
                            hint = strings.noBudgetsHint
                        )
                    }
                } else {
                    val showBadges = uiState.activeProfileId == ProfileIds.ALL && uiState.userProfiles.size > 1
                    val profilesById = uiState.userProfiles.associateBy { it.id }
                    items(uiState.budgetProgress, key = { "${it.budget.profileId}_${it.budget.categoryId}" }) { item ->
                        val statusColor = when (item.status) {
                            BudgetHealthStatus.SAFE -> financeColors.income
                            BudgetHealthStatus.WARNING -> financeColors.warning
                            BudgetHealthStatus.EXCEEDED -> financeColors.expense
                        }
                        val statusText = when (item.status) {
                            BudgetHealthStatus.SAFE -> strings.statusSafe
                            BudgetHealthStatus.WARNING -> strings.statusNearLimit
                            BudgetHealthStatus.EXCEEDED -> strings.statusExceeded
                        }
                        val title = item.category?.displayName(strings.language) ?: strings.overallMonthlyBudget
                        val budgetBadge = if (showBadges) {
                            if (item.budget.profileId == ProfileIds.ALL) {
                                strings.allFamilyLabel to 0xFF102A43L
                            } else {
                                profilesById[item.budget.profileId]?.let {
                                    it.localizedDisplayName(strings) to it.colorHex
                                }
                            }
                        } else null

                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = title,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (budgetBadge != null) {
                                                ProfileBadgePill(
                                                    name = budgetBadge.first,
                                                    colorHex = budgetBadge.second
                                                )
                                            }
                                        }
                                        Text(
                                            text = statusText,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = statusColor
                                        )
                                    }
                                    IconButton(onClick = { onDeleteBudget(item.budget.profileId, item.budget.categoryId) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = strings.delete,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                LinearProgressIndicator(
                                    progress = { item.progressFraction.coerceIn(0f, 1f) },
                                    color = statusColor,
                                    trackColor = statusColor.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(50))
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    val spentFmt = SupportedCurrencies.formatAmount(item.spentInLkr, displayCurrency, rates, strings.language)
                                    val limitFmt = SupportedCurrencies.formatAmount(item.limitInLkr, displayCurrency, rates, strings.language)
                                    Text(
                                        text = "${strings.spentLabel}: $spentFmt",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${strings.monthlyLimit}: $limitFmt",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                item {
                    DailyReminderCard(
                        reminderEnabled = uiState.preferences.reminderEnabled,
                        reminderHour = uiState.preferences.reminderHour,
                        reminderMinute = uiState.preferences.reminderMinute,
                        onToggleReminder = onToggleDailyReminder,
                        onSendTestReminder = onSendTestReminder,
                        onPermissionNeeded = onPermissionNeeded
                    )
                }

                item {
                    Button(
                        onClick = {
                            editingGoal = null
                            showGoalDialog = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_savings_goal_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.addSavingsGoal)
                    }
                }

                if (uiState.savingsGoals.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Savings,
                            title = strings.savingsGoalsTitle,
                            hint = strings.noSavingsGoalsHint
                        )
                    }
                } else {
                    val showGoalBadges = uiState.activeProfileId == ProfileIds.ALL && uiState.userProfiles.size > 1
                    val goalProfilesById = uiState.userProfiles.associateBy { it.id }
                    items(uiState.savingsGoals, key = { it.id }) { goal ->
                        val ratio = (goal.savedInLkr / goal.targetInLkr.coerceAtLeast(1.0)).toFloat()
                        val percent = (ratio * 100f).toInt().coerceAtLeast(0)
                        val reached = goal.savedInLkr >= goal.targetInLkr && goal.targetInLkr > 0.0
                        val accentColor = if (reached) financeColors.income else MaterialTheme.colorScheme.primary
                        val goalBadge = if (showGoalBadges) {
                            goalProfilesById[goal.profileId]?.let {
                                it.localizedDisplayName(strings) to it.colorHex
                            }
                        } else null

                        Card(
                            onClick = {
                                editingGoal = goal
                                showGoalDialog = true
                            },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("savings_goal_card_${goal.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = goal.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (goalBadge != null) {
                                                ProfileBadgePill(
                                                    name = goalBadge.first,
                                                    colorHex = goalBadge.second
                                                )
                                            }
                                        }
                                        if (goal.note.isNotBlank()) {
                                            Text(
                                                text = goal.note,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    if (reached) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = financeColors.income.copy(alpha = 0.14f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = financeColors.income,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = strings.goalReachedBadge,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = financeColors.income
                                                )
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = "$percent%",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = accentColor
                                        )
                                    }
                                }

                                LinearProgressIndicator(
                                    progress = { ratio.coerceIn(0f, 1f) },
                                    color = accentColor,
                                    trackColor = accentColor.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(50))
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    val savedFmt = SupportedCurrencies.formatAmount(goal.savedInLkr, displayCurrency, rates, strings.language)
                                    val targetFmt = SupportedCurrencies.formatAmount(goal.targetInLkr, displayCurrency, rates, strings.language)
                                    Text(
                                        text = "${strings.savedSoFarLabel}: $savedFmt",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = accentColor
                                    )
                                    Text(
                                        text = "${strings.targetAmountLabel}: $targetFmt",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    OutlinedButton(
                                        onClick = { contributingGoal = goal },
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("contribute_goal_${goal.id}")
                                    ) {
                                        Text(strings.contributeAction, style = MaterialTheme.typography.labelMedium)
                                    }

                                    IconButton(onClick = { onDeleteSavingsGoal(goal.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = strings.delete,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                item {
                    Button(
                        onClick = {
                            editingRecurring = null
                            showRecurringDialog = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_recurring_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.addRecurring)
                    }
                }

                if (uiState.recurringRules.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Autorenew,
                            title = strings.recurringBillsTitle,
                            hint = strings.noRecurringHint
                        )
                    }
                } else {
                    val now = System.currentTimeMillis()
                    val showRuleBadges = uiState.activeProfileId == ProfileIds.ALL && uiState.userProfiles.size > 1
                    val ruleProfilesById = uiState.userProfiles.associateBy { it.id }
                    items(uiState.recurringRules, key = { it.id }) { rule ->
                        val cat = CategoryCatalog.byId(rule.categoryId, rule.transactionType, uiState.customCategories)
                        val isDue = rule.isActive && rule.nextDueMillis <= now
                        val dueStr = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(rule.nextDueMillis))
                        val ruleBadge = if (showRuleBadges) {
                            ruleProfilesById[rule.profileId]?.let {
                                it.localizedDisplayName(strings) to it.colorHex
                            }
                        } else null

                        Card(
                            onClick = {
                                editingRecurring = rule
                                showRecurringDialog = true
                            },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(
                                1.dp,
                                if (isDue) financeColors.accent else financeColors.cardBorder.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = cat.icon,
                                        contentDescription = null,
                                        tint = cat.color,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = rule.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (ruleBadge != null) {
                                                ProfileBadgePill(
                                                    name = ruleBadge.first,
                                                    colorHex = ruleBadge.second
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${strings.frequencyLabel(rule.recurringFrequency)} • ${strings.nextDueLabel}: $dueStr",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = rule.isActive,
                                        onCheckedChange = { onToggleRecurringActive(rule) }
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = SupportedCurrencies.formatAmount(
                                            amountInLkr = rule.amountInLkr,
                                            targetCurrencyCode = displayCurrency,
                                            ratesLkrPerUnit = rates,
                                            language = strings.language
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (rule.transactionType == TransactionType.INCOME) financeColors.income else financeColors.expense
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { onLogRecurringNow(rule) },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                        ) {
                                            Text(strings.logNow, style = MaterialTheme.typography.labelMedium)
                                        }
                                        IconButton(onClick = { onDeleteRecurringRule(rule.id) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = strings.delete
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBudgetDialog) {
        BudgetEditorDialog(
            defaultCurrency = displayCurrency,
            customCategories = uiState.customCategories,
            userProfiles = uiState.userProfiles,
            activeProfileId = uiState.activeProfileId,
            onSave = { catId, amount, curr, profId ->
                onSaveBudget(catId, amount, curr, profId)
                if (catId == "ALL") {
                    onSavePredefinedBudget(amount, curr)
                }
                showBudgetDialog = false
            },
            onDismiss = { showBudgetDialog = false }
        )
    }

    if (showRecurringDialog) {
        RecurringEditorDialog(
            existing = editingRecurring,
            defaultCurrency = displayCurrency,
            customCategories = uiState.customCategories,
            userProfiles = uiState.userProfiles,
            activeProfileId = uiState.activeProfileId,
            onSave = { title, amount, curr, type, catId, payMethod, freq, note, profId ->
                onSaveRecurringRule(
                    editingRecurring?.id ?: 0L,
                    title,
                    amount,
                    curr,
                    type,
                    catId,
                    payMethod,
                    freq,
                    editingRecurring?.nextDueMillis ?: System.currentTimeMillis(),
                    editingRecurring?.isActive ?: true,
                    note,
                    profId
                )
                showRecurringDialog = false
            },
            onDismiss = { showRecurringDialog = false }
        )
    }

    if (showGoalDialog) {
        SavingsGoalEditorDialog(
            existing = editingGoal,
            defaultCurrency = displayCurrency,
            userProfiles = uiState.userProfiles,
            activeProfileId = uiState.activeProfileId,
            onSave = { existingId, title, target, saved, curr, note, profId ->
                onSaveSavingsGoal(existingId, title, target, saved, curr, true, note, profId)
                showGoalDialog = false
                editingGoal = null
            },
            onDismiss = {
                showGoalDialog = false
                editingGoal = null
            }
        )
    }

    contributingGoal?.let { goal ->
        ContributeGoalDialog(
            goal = goal,
            defaultCurrency = displayCurrency,
            onContribute = { amt, curr ->
                onContributeToSavingsGoal(goal, amt, curr)
                contributingGoal = null
            },
            onDismiss = { contributingGoal = null }
        )
    }
}

@Composable
fun DailyReminderCard(
    reminderEnabled: Boolean,
    reminderHour: Int,
    reminderMinute: Int,
    onToggleReminder: (enabled: Boolean, hour: Int, minute: Int, title: String, body: String) -> Unit,
    onSendTestReminder: (title: String, body: String) -> Unit,
    onPermissionNeeded: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val financeColors = LocalFinanceColors.current
    val context = LocalContext.current
    var pendingAction by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            when (pendingAction) {
                "enable" -> onToggleReminder(
                    true,
                    reminderHour,
                    reminderMinute,
                    strings.reminderNotificationTitle,
                    strings.reminderNotificationBody
                )
                "test" -> onSendTestReminder(
                    strings.reminderNotificationTitle,
                    strings.reminderNotificationBody
                )
            }
        } else {
            onPermissionNeeded(strings.permissionNeededMsg)
        }
        pendingAction = null
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        border = BorderStroke(1.dp, financeColors.accent.copy(alpha = 0.5f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Column {
                        Text(
                            text = strings.reminderToggleLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = strings.reminderToggleDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = reminderEnabled,
                    onCheckedChange = { enable ->
                        if (!enable) {
                            onToggleReminder(
                                false,
                                reminderHour,
                                reminderMinute,
                                strings.reminderNotificationTitle,
                                strings.reminderNotificationBody
                            )
                        } else if (ReminderScheduler.hasNotificationPermission(context) ||
                            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                        ) {
                            onToggleReminder(
                                true,
                                reminderHour,
                                reminderMinute,
                                strings.reminderNotificationTitle,
                                strings.reminderNotificationBody
                            )
                        } else {
                            pendingAction = "enable"
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    modifier = Modifier.testTag("reminder_toggle_switch")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.reminderTimeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = financeColors.accentText,
                    fontWeight = FontWeight.SemiBold
                )
                OutlinedButton(
                    onClick = {
                        if (ReminderScheduler.hasNotificationPermission(context) ||
                            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                        ) {
                            onSendTestReminder(
                                strings.reminderNotificationTitle,
                                strings.reminderNotificationBody
                            )
                        } else {
                            pendingAction = "test"
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("test_reminder_button")
                ) {
                    Text(strings.sendTestReminder, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
