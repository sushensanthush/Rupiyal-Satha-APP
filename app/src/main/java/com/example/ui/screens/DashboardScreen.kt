package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.RecurringRuleEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.CategoryCatalog
import com.example.data.model.ProfileIds
import com.example.data.model.SupportedCurrencies
import com.example.data.model.TimeframePeriod
import com.example.ui.BudgetHealthStatus
import com.example.ui.FinanceUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TimeframeStepperBar
import com.example.ui.components.TransactionRowCard
import com.example.ui.components.localizedDisplayName
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.MintBright

@Composable
fun DashboardScreen(
    uiState: FinanceUiState,
    onSelectTimeframe: (TimeframePeriod) -> Unit,
    onStepPeriod: (Int) -> Unit,
    onResetToday: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onViewAllTransactions: () -> Unit,
    onOpenBudgets: () -> Unit,
    onLogRecurringNow: (RecurringRuleEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val financeColors = LocalFinanceColors.current
    val displayCurrency = uiState.preferences.displayCurrency
    val rates = uiState.ratesLkrPerUnit

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            TimeframeStepperBar(
                activeTimeframe = uiState.activeTimeframe,
                periodLabel = uiState.periodLabel,
                onSelectTimeframe = onSelectTimeframe,
                onStepPeriod = onStepPeriod,
                onResetToday = onResetToday
            )
        }

        // Hero Net Balance Card
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.2.dp, MintBright.copy(alpha = 0.45f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    financeColors.heroStart,
                                    financeColors.heroEnd
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                val profileLabel = if (uiState.activeProfileId == ProfileIds.ALL) {
                                    strings.allFamilyLabel
                                } else {
                                    uiState.activeProfile?.localizedDisplayName(strings)
                                }
                                val headerTag = if (uiState.userProfiles.size > 1 && profileLabel != null) {
                                    "$profileLabel • ${strings.timeframeLabel(uiState.activeTimeframe)} • ${strings.netBalance}"
                                } else {
                                    "${strings.timeframeLabel(uiState.activeTimeframe)} • ${strings.netBalance}"
                                }
                                Text(
                                    text = headerTag,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFFA7F3D0)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                AnimatedContent(
                                    targetState = SupportedCurrencies.formatAmount(
                                        amountInLkr = uiState.netBalanceInLkr,
                                        targetCurrencyCode = displayCurrency,
                                        ratesLkrPerUnit = rates,
                                        language = strings.language
                                    ),
                                    label = "balance_anim"
                                ) { balanceText ->
                                    Text(
                                        text = balanceText,
                                        style = MaterialTheme.typography.displaySmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0x2834D399),
                                border = BorderStroke(1.dp, MintBright.copy(alpha = 0.55f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = strings.savingsRate,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFD1FAE5)
                                    )
                                    Text(
                                        text = "${uiState.savingsRatePercent}%",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MintBright
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0x24FFFFFF),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(Color(0x334ADE80)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ArrowDownward,
                                            contentDescription = strings.income,
                                            tint = Color(0xFF86EFAC),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = strings.income,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFCBD5E1)
                                        )
                                        Text(
                                            text = SupportedCurrencies.formatAmount(
                                                amountInLkr = uiState.totalIncomeInLkr,
                                                targetCurrencyCode = displayCurrency,
                                                ratesLkrPerUnit = rates,
                                                language = strings.language
                                            ),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0x24FFFFFF),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(Color(0x33FCA5A5)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ArrowUpward,
                                            contentDescription = strings.expenses,
                                            tint = Color(0xFFFCA5A5),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = strings.expenses,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFCBD5E1)
                                        )
                                        Text(
                                            text = SupportedCurrencies.formatAmount(
                                                amountInLkr = uiState.totalExpenseInLkr,
                                                targetCurrencyCode = displayCurrency,
                                                ratesLkrPerUnit = rates,
                                                language = strings.language
                                            ),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Budget Watch Banner
        if (uiState.alertBudgets.isNotEmpty()) {
            item {
                val topAlert = uiState.alertBudgets.first()
                val isExceeded = topAlert.status == BudgetHealthStatus.EXCEEDED
                val alertColor = if (isExceeded) financeColors.expense else financeColors.warning
                val catLabel = topAlert.category?.displayName(strings.language) ?: strings.overallMonthlyBudget
                val statusWord = if (isExceeded) strings.budgetExceededShort else strings.budgetWarningShort

                Card(
                    onClick = onOpenBudgets,
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = alertColor.copy(alpha = 0.12f)),
                    border = BorderStroke(1.dp, alertColor.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = alertColor
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.budgetAlertBannerTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = alertColor,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$catLabel: $statusWord (${(topAlert.progressFraction * 100).toInt()}%)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Due Recurring Bills Strip
        if (uiState.dueRecurringRules.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = financeColors.accentText,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.dueBillsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.dueRecurringRules, key = { it.id }) { rule ->
                            val cat = CategoryCatalog.byId(
                                rule.categoryId,
                                rule.transactionType,
                                uiState.customCategories
                            )
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, financeColors.accent.copy(alpha = 0.55f)),
                                modifier = Modifier.width(220.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = cat.icon,
                                            contentDescription = null,
                                            tint = cat.color,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = rule.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = SupportedCurrencies.formatAmount(
                                            amountInLkr = rule.amountInLkr,
                                            targetCurrencyCode = displayCurrency,
                                            ratesLkrPerUnit = rates,
                                            language = strings.language
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Button(
                                        onClick = { onLogRecurringNow(rule) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("log_recurring_${rule.id}")
                                    ) {
                                        Text(strings.logNow, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent Activity Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.recentTransactions,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (uiState.periodTransactions.isNotEmpty()) {
                    TextButton(
                        onClick = onViewAllTransactions,
                        modifier = Modifier.testTag("view_all_transactions_button")
                    ) {
                        Text(strings.viewAll)
                    }
                }
            }
        }

        if (uiState.periodTransactions.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = strings.noTransactionsTitle,
                    hint = strings.noTransactionsHint,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else {
            val showBadges = uiState.activeProfileId == ProfileIds.ALL && uiState.userProfiles.size > 1
            val profilesById = uiState.userProfiles.associateBy { it.id }
            items(uiState.periodTransactions.take(6), key = { it.id }) { tx ->
                val badge = if (showBadges) {
                    profilesById[tx.profileId]?.let { it.localizedDisplayName(strings) to it.colorHex }
                } else null
                TransactionRowCard(
                    transaction = tx,
                    displayCurrencyCode = displayCurrency,
                    ratesLkrPerUnit = rates,
                    customCategories = uiState.customCategories,
                    profileBadge = badge,
                    onClick = { onEditTransaction(tx) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}
