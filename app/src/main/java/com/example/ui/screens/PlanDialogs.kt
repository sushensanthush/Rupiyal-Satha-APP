package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.CustomCategoryEntity
import com.example.data.local.RecurringRuleEntity
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.CategoryCatalog
import com.example.data.model.PaymentMethod
import com.example.data.model.ProfileIds
import com.example.data.model.RecurringFrequency
import com.example.data.model.SupportedCurrencies
import com.example.data.model.TransactionType
import com.example.ui.components.localizedDisplayName
import com.example.ui.i18n.LocalAppStrings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BudgetEditorDialog(
    defaultCurrency: String,
    customCategories: List<CustomCategoryEntity>,
    userProfiles: List<UserProfileEntity>,
    activeProfileId: String,
    onSave: (categoryId: String, amount: Double, currencyCode: String, profileId: String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    var selectedCategoryId by remember { mutableStateOf("ALL") }
    var selectedCurrency by remember { mutableStateOf(defaultCurrency) }
    var selectedProfileId by remember { mutableStateOf(activeProfileId) }
    var amountText by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val expenseCats = CategoryCatalog.forType(TransactionType.EXPENSE, customCategories)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.setBudget) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(strings.categoryLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedCategoryId == "ALL",
                        onClick = { selectedCategoryId = "ALL" },
                        label = { Text(strings.overallMonthlyBudget) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                    expenseCats.forEach { cat ->
                        FilterChip(
                            selected = selectedCategoryId == cat.id,
                            onClick = { selectedCategoryId = cat.id },
                            label = { Text(cat.displayName(strings.language)) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }

                Text(strings.currencyLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SupportedCurrencies.all.forEach { spec ->
                        FilterChip(
                            selected = selectedCurrency == spec.code,
                            onClick = { selectedCurrency = spec.code },
                            label = { Text(spec.code) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }

                if (userProfiles.size > 1) {
                    Text(strings.memberLabel, style = MaterialTheme.typography.labelMedium)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedProfileId == ProfileIds.ALL,
                            onClick = { selectedProfileId = ProfileIds.ALL },
                            label = { Text(strings.allFamilyLabel) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                        userProfiles.forEach { profile ->
                            FilterChip(
                                selected = selectedProfileId == profile.id,
                                onClick = { selectedProfileId = profile.id },
                                label = { Text(profile.localizedDisplayName(strings)) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        errorText = null
                    },
                    label = { Text("${strings.monthlyLimit} ($selectedCurrency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    isError = errorText != null,
                    supportingText = errorText?.let { err -> { Text(err) } },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = amountText.toDoubleOrNull()
                    if (parsed == null || parsed <= 0.0) {
                        errorText = strings.validationAmountError
                    } else {
                        onSave(selectedCategoryId, parsed, selectedCurrency, selectedProfileId)
                    }
                }
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecurringEditorDialog(
    existing: RecurringRuleEntity?,
    defaultCurrency: String,
    customCategories: List<CustomCategoryEntity>,
    userProfiles: List<UserProfileEntity>,
    activeProfileId: String,
    onSave: (
        title: String,
        amount: Double,
        currency: String,
        type: TransactionType,
        categoryId: String,
        paymentMethod: PaymentMethod,
        frequency: RecurringFrequency,
        note: String,
        profileId: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    var type by remember { mutableStateOf(existing?.transactionType ?: TransactionType.EXPENSE) }
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var amountText by remember {
        mutableStateOf(
            if (existing != null) {
                if (existing.amountOriginal % 1.0 == 0.0) existing.amountOriginal.toLong().toString()
                else existing.amountOriginal.toString()
            } else ""
        )
    }
    var currency by remember { mutableStateOf(existing?.currencyCode ?: defaultCurrency) }
    var categoryId by remember {
        mutableStateOf(
            existing?.categoryId ?: CategoryCatalog.forType(type, customCategories).first().id
        )
    }
    var paymentMethod by remember {
        mutableStateOf(existing?.let { PaymentMethod.fromId(it.paymentMethod) } ?: PaymentMethod.CASH)
    }
    var selectedProfileId by remember {
        mutableStateOf(
            existing?.profileId
                ?: if (activeProfileId == ProfileIds.ALL) ProfileIds.DEFAULT_ME else activeProfileId
        )
    }
    var frequency by remember { mutableStateOf(existing?.recurringFrequency ?: RecurringFrequency.MONTHLY) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val categories = CategoryCatalog.forType(type, customCategories)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) strings.addRecurring else strings.editRecurring) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == TransactionType.EXPENSE,
                        onClick = {
                            type = TransactionType.EXPENSE
                            val next = CategoryCatalog.forType(TransactionType.EXPENSE, customCategories)
                            if (next.none { it.id == categoryId }) categoryId = next.first().id
                        },
                        label = { Text(strings.expense) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                    FilterChip(
                        selected = type == TransactionType.INCOME,
                        onClick = {
                            type = TransactionType.INCOME
                            val next = CategoryCatalog.forType(TransactionType.INCOME, customCategories)
                            if (next.none { it.id == categoryId }) categoryId = next.first().id
                        },
                        label = { Text(strings.income) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        errorMsg = null
                    },
                    label = { Text(strings.titleLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        errorMsg = null
                    },
                    label = { Text("${strings.amountLabel} ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(strings.currencyLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SupportedCurrencies.all.forEach { spec ->
                        FilterChip(
                            selected = currency == spec.code,
                            onClick = { currency = spec.code },
                            label = { Text(spec.code) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }

                Text(strings.categoryLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = categoryId == cat.id,
                            onClick = { categoryId = cat.id },
                            label = { Text(cat.displayName(strings.language)) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }

                Text(strings.paymentMethodLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PaymentMethod.entries.forEach { method ->
                        FilterChip(
                            selected = paymentMethod == method,
                            onClick = { paymentMethod = method },
                            label = { Text(strings.paymentMethodLabel(method)) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }

                Text(strings.frequencyLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RecurringFrequency.entries.forEach { freq ->
                        FilterChip(
                            selected = frequency == freq,
                            onClick = { frequency = freq },
                            label = { Text(strings.frequencyLabel(freq)) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }

                if (userProfiles.size > 1) {
                    Text(strings.memberLabel, style = MaterialTheme.typography.labelMedium)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        userProfiles.forEach { profile ->
                            FilterChip(
                                selected = selectedProfileId == profile.id,
                                onClick = { selectedProfileId = profile.id },
                                label = { Text(profile.localizedDisplayName(strings)) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                        }
                    }
                }

                errorMsg?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull()
                    when {
                        title.isBlank() -> errorMsg = strings.validationTitleError
                        amt == null || amt <= 0.0 -> errorMsg = strings.validationAmountError
                        else -> onSave(title, amt, currency, type, categoryId, paymentMethod, frequency, "", selectedProfileId)
                    }
                }
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SavingsGoalEditorDialog(
    existing: SavingsGoalEntity?,
    defaultCurrency: String,
    userProfiles: List<UserProfileEntity>,
    activeProfileId: String,
    onSave: (
        existingId: Long,
        title: String,
        targetAmount: Double,
        savedAmount: Double,
        currencyCode: String,
        note: String,
        profileId: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var currency by remember { mutableStateOf(existing?.currencyCode ?: defaultCurrency) }
    var selectedProfileId by remember {
        mutableStateOf(
            existing?.profileId
                ?: if (activeProfileId == ProfileIds.ALL) ProfileIds.DEFAULT_ME else activeProfileId
        )
    }
    var targetText by remember {
        mutableStateOf(
            if (existing != null) {
                if (existing.targetAmountOriginal % 1.0 == 0.0) existing.targetAmountOriginal.toLong().toString()
                else existing.targetAmountOriginal.toString()
            } else ""
        )
    }
    var savedText by remember {
        mutableStateOf(
            if (existing != null && existing.savedAmountOriginal > 0.0) {
                if (existing.savedAmountOriginal % 1.0 == 0.0) existing.savedAmountOriginal.toLong().toString()
                else existing.savedAmountOriginal.toString()
            } else "0"
        )
    }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) strings.addSavingsGoal else strings.editSavingsGoal) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        errorMsg = null
                    },
                    label = { Text(strings.goalTitleLabel) },
                    placeholder = { Text(strings.goalTitlePlaceholder) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_title_input")
                )

                Text(strings.currencyLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SupportedCurrencies.all.forEach { spec ->
                        FilterChip(
                            selected = currency == spec.code,
                            onClick = { currency = spec.code },
                            label = { Text(spec.code) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }

                OutlinedTextField(
                    value = targetText,
                    onValueChange = {
                        targetText = it
                        errorMsg = null
                    },
                    label = { Text("${strings.targetAmountLabel} ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_target_input")
                )

                OutlinedTextField(
                    value = savedText,
                    onValueChange = {
                        savedText = it
                        errorMsg = null
                    },
                    label = { Text("${strings.savedSoFarLabel} ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_saved_input")
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(strings.noteLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (userProfiles.size > 1) {
                    Text(strings.memberLabel, style = MaterialTheme.typography.labelMedium)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        userProfiles.forEach { profile ->
                            FilterChip(
                                selected = selectedProfileId == profile.id,
                                onClick = { selectedProfileId = profile.id },
                                label = { Text(profile.localizedDisplayName(strings)) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                        }
                    }
                }

                errorMsg?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val target = targetText.toDoubleOrNull()
                    val saved = savedText.toDoubleOrNull() ?: 0.0
                    when {
                        title.isBlank() -> errorMsg = strings.validationTitleError
                        target == null || target <= 0.0 -> errorMsg = strings.validationAmountError
                        saved < 0.0 -> errorMsg = strings.validationAmountError
                        else -> onSave(existing?.id ?: 0L, title, target, saved, currency, note, selectedProfileId)
                    }
                },
                modifier = Modifier.testTag("goal_save_button")
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContributeGoalDialog(
    goal: SavingsGoalEntity,
    defaultCurrency: String,
    onContribute: (amount: Double, currencyCode: String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    var amountText by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf(goal.currencyCode.ifBlank { defaultCurrency }) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.contributeAction} • ${goal.title}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SupportedCurrencies.all.forEach { spec ->
                        FilterChip(
                            selected = currency == spec.code,
                            onClick = { currency = spec.code },
                            label = { Text(spec.code) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        errorMsg = null
                    },
                    label = { Text("${strings.contributeAmountLabel} ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { err -> { Text(err) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_contribute_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull()
                    if (amt == null || amt <= 0.0) {
                        errorMsg = strings.validationAmountError
                    } else {
                        onContribute(amt, currency)
                    }
                },
                modifier = Modifier.testTag("goal_contribute_save_button")
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
