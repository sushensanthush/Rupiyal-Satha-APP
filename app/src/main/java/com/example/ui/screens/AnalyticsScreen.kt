package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.SupportedCurrencies
import com.example.data.model.TimeframePeriod
import com.example.ui.CategoryBreakdownItem
import com.example.ui.FinanceUiState
import com.example.ui.TrendBucket
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TimeframeStepperBar
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalFinanceColors
import kotlin.math.roundToInt

@Composable
fun AnalyticsScreen(
    uiState: FinanceUiState,
    onSelectTimeframe: (TimeframePeriod) -> Unit,
    onStepPeriod: (Int) -> Unit,
    onResetToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val financeColors = LocalFinanceColors.current
    val displayCurrency = uiState.preferences.displayCurrency
    val rates = uiState.ratesLkrPerUnit
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }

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

        if (uiState.periodTransactions.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.AutoGraph,
                    title = strings.spendingBreakdown,
                    hint = strings.noAnalyticsData,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else {
            // KPI Trio Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnalyticsKpiCard(
                        label = strings.dailyAverageSpend,
                        value = SupportedCurrencies.formatAmount(
                            amountInLkr = uiState.dailyAverageExpenseInLkr,
                            targetCurrencyCode = displayCurrency,
                            ratesLkrPerUnit = rates,
                            language = strings.language
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    AnalyticsKpiCard(
                        label = strings.topCategory,
                        value = uiState.expenseBreakdown.firstOrNull()?.category?.displayName(strings.language) ?: "—",
                        modifier = Modifier.weight(1f)
                    )
                    AnalyticsKpiCard(
                        label = strings.transactionCountLabel,
                        value = uiState.periodTransactions.size.toString(),
                        modifier = Modifier.weight(0.75f)
                    )
                }
            }

            // Donut Breakdown Card
            if (uiState.expenseBreakdown.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, financeColors.cardBorder.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = strings.spendingBreakdown,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            val highlighted = uiState.expenseBreakdown.firstOrNull { it.category.id == selectedCategoryId }
                                ?: uiState.expenseBreakdown.first()

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                ExpenseDonutChart(
                                    items = uiState.expenseBreakdown,
                                    selectedCategoryId = highlighted.category.id,
                                    modifier = Modifier.size(170.dp)
                                )
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${(highlighted.shareFraction * 100f).roundToInt()}%",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = highlighted.category.color
                                    )
                                    Text(
                                        text = highlighted.category.displayName(strings.language),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                uiState.expenseBreakdown.forEach { item ->
                                    val isSelected = item.category.id == highlighted.category.id
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) item.category.color.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { selectedCategoryId = item.category.id }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(item.category.color)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = item.category.displayName(strings.language),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.weight(1f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${(item.shareFraction * 100f).roundToInt()}%",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = SupportedCurrencies.formatAmount(
                                                    amountInLkr = item.totalInLkr,
                                                    targetCurrencyCode = displayCurrency,
                                                    ratesLkrPerUnit = rates,
                                                    language = strings.language
                                                ),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Cashflow Trend Bar Chart
            if (uiState.trendBuckets.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, financeColors.cardBorder.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.trendOverTime,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    LegendDot(color = financeColors.income, label = strings.income)
                                    LegendDot(color = financeColors.expense, label = strings.expenses)
                                }
                            }

                            CashflowBarChart(
                                buckets = uiState.trendBuckets,
                                incomeColor = financeColors.income,
                                expenseColor = financeColors.expense,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                uiState.trendBuckets.forEach { bucket ->
                                    Text(
                                        text = bucket.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Smart Local Insights
            item {
                val topCat = uiState.expenseBreakdown.firstOrNull()
                val insightLines = buildList {
                    if (topCat != null) {
                        val pct = (topCat.shareFraction * 100f).roundToInt()
                        val catName = topCat.category.displayName(strings.language)
                        add(strings.insightTopCategory(catName, pct))
                    }
                    if (uiState.totalIncomeInLkr > 0.0) {
                        val savedStr = SupportedCurrencies.formatAmount(
                            amountInLkr = uiState.netBalanceInLkr,
                            targetCurrencyCode = displayCurrency,
                            ratesLkrPerUnit = rates,
                            language = strings.language
                        )
                        add(strings.insightNetCashflow(savedStr, uiState.savingsRatePercent))
                    }
                }

                if (insightLines.isNotEmpty()) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        border = BorderStroke(1.dp, financeColors.accent.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Insights,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = strings.smartInsights,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            insightLines.forEach { line ->
                                Text(
                                    text = "• $line",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsKpiCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val financeColors = LocalFinanceColors.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, financeColors.cardBorder.copy(alpha = 0.55f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ExpenseDonutChart(
    items: List<CategoryBreakdownItem>,
    selectedCategoryId: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val baseStroke = 26.dp.toPx()
        val selectedStroke = 32.dp.toPx()
        var startAngle = -90f
        items.forEach { item ->
            val sweep = (item.shareFraction * 360f).coerceAtLeast(3f)
            val isSelected = item.category.id == selectedCategoryId
            val strokeWidth = if (isSelected) selectedStroke else baseStroke
            drawArc(
                color = item.category.color,
                startAngle = startAngle,
                sweepAngle = (sweep - 2f).coerceAtLeast(1.5f),
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
            )
            startAngle += sweep
        }
    }
}

@Composable
private fun CashflowBarChart(
    buckets: List<TrendBucket>,
    incomeColor: androidx.compose.ui.graphics.Color,
    expenseColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val maxVal = buckets.maxOfOrNull { maxOf(it.incomeInLkr, it.expenseInLkr) }?.coerceAtLeast(1.0) ?: 1.0
        val count = buckets.size.coerceAtLeast(1)
        val groupWidth = size.width / count
        val barWidth = (groupWidth * 0.28f).coerceIn(6.dp.toPx(), 18.dp.toPx())
        val gap = 3.dp.toPx()

        buckets.forEachIndexed { idx, bucket ->
            val centerX = groupWidth * idx + groupWidth / 2f
            val incHeight = ((bucket.incomeInLkr / maxVal) * (size.height - 8.dp.toPx())).toFloat()
            val expHeight = ((bucket.expenseInLkr / maxVal) * (size.height - 8.dp.toPx())).toFloat()

            if (incHeight > 0f) {
                drawRoundRect(
                    color = incomeColor,
                    topLeft = Offset(centerX - barWidth - gap / 2f, size.height - incHeight),
                    size = Size(barWidth, incHeight),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
            }
            if (expHeight > 0f) {
                drawRoundRect(
                    color = expenseColor,
                    topLeft = Offset(centerX + gap / 2f, size.height - expHeight),
                    size = Size(barWidth, expHeight),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
