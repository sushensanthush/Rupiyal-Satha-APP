package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.TransactionEntity
import com.example.data.model.CategoryCatalog
import com.example.data.model.ProfileIds
import com.example.data.model.TimeframePeriod
import com.example.data.model.TransactionType
import com.example.ui.FinanceUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TimeframeStepperBar
import com.example.ui.components.TransactionRowCard
import com.example.ui.components.localizedDisplayName
import com.example.ui.i18n.LocalAppStrings

@Composable
fun LedgerScreen(
    uiState: FinanceUiState,
    onSelectTimeframe: (TimeframePeriod) -> Unit,
    onStepPeriod: (Int) -> Unit,
    onResetToday: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectTypeFilter: (TransactionType?) -> Unit,
    onSelectCategoryFilter: (String?) -> Unit,
    onClearFilters: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var pendingDeleteTx by remember { mutableStateOf<TransactionEntity?>(null) }

    val availableCategories = when (uiState.ledgerTypeFilter) {
        TransactionType.INCOME -> CategoryCatalog.forType(TransactionType.INCOME, uiState.customCategories)
        TransactionType.EXPENSE -> CategoryCatalog.forType(TransactionType.EXPENSE, uiState.customCategories)
        null -> CategoryCatalog.forType(TransactionType.EXPENSE, uiState.customCategories) +
            CategoryCatalog.forType(TransactionType.INCOME, uiState.customCategories)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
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

        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text(strings.searchPlaceholder) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = strings.clearFilters)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("ledger_search_input")
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = uiState.ledgerTypeFilter == null,
                        onClick = { onSelectTypeFilter(null) },
                        label = { Text(strings.allTypes) }
                    )
                    FilterChip(
                        selected = uiState.ledgerTypeFilter == TransactionType.EXPENSE,
                        onClick = { onSelectTypeFilter(TransactionType.EXPENSE) },
                        label = { Text(strings.expenses) }
                    )
                    FilterChip(
                        selected = uiState.ledgerTypeFilter == TransactionType.INCOME,
                        onClick = { onSelectTypeFilter(TransactionType.INCOME) },
                        label = { Text(strings.income) }
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    if (uiState.searchQuery.isNotEmpty() || uiState.ledgerTypeFilter != null || uiState.ledgerCategoryFilter != null) {
                        TextButton(onClick = onClearFilters) {
                            Text(strings.clearFilters)
                        }
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = uiState.ledgerCategoryFilter == null,
                            onClick = { onSelectCategoryFilter(null) },
                            label = { Text(strings.allCategories) }
                        )
                    }
                    items(availableCategories, key = { it.id }) { cat ->
                        FilterChip(
                            selected = uiState.ledgerCategoryFilter == cat.id,
                            onClick = {
                                onSelectCategoryFilter(if (uiState.ledgerCategoryFilter == cat.id) null else cat.id)
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(cat.displayName(strings.language)) }
                        )
                    }
                }
            }
        }

        if (uiState.filteredLedgerTransactions.isEmpty()) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                EmptyStateCard(
                    icon = Icons.Rounded.ReceiptLong,
                    title = strings.noTransactionsTitle,
                    hint = strings.noTransactionsHint,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else {
            val showBadges = uiState.activeProfileId == ProfileIds.ALL && uiState.userProfiles.size > 1
            val profilesById = uiState.userProfiles.associateBy { it.id }
            items(uiState.filteredLedgerTransactions, key = { it.id }) { tx ->
                val badge = if (showBadges) {
                    profilesById[tx.profileId]?.let { it.localizedDisplayName(strings) to it.colorHex }
                } else null
                TransactionRowCard(
                    transaction = tx,
                    displayCurrencyCode = uiState.preferences.displayCurrency,
                    ratesLkrPerUnit = uiState.ratesLkrPerUnit,
                    customCategories = uiState.customCategories,
                    profileBadge = badge,
                    onClick = { onEditTransaction(tx) },
                    onDeleteClick = { pendingDeleteTx = tx },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }

    pendingDeleteTx?.let { txToDelete ->
        AlertDialog(
            onDismissRequest = { pendingDeleteTx = null },
            title = { Text(strings.deleteConfirmTitle) },
            text = { Text("${txToDelete.title}\n\n${strings.deleteConfirmBody}") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteTransaction(txToDelete.id)
                        pendingDeleteTx = null
                    }
                ) {
                    Text(strings.delete, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteTx = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
