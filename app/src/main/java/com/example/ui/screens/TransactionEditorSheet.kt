package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.CustomCategoryEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.CategoryCatalog
import com.example.data.model.PaymentMethod
import com.example.data.model.ProfileIds
import com.example.data.model.SupportedCurrencies
import com.example.data.model.TransactionType
import com.example.ui.components.localizedDisplayName
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalFinanceColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionEditorSheet(
    existing: TransactionEntity?,
    defaultCurrencyCode: String,
    ratesLkrPerUnit: Map<String, Double>,
    customCategories: List<CustomCategoryEntity>,
    userProfiles: List<UserProfileEntity>,
    activeProfileId: String,
    lastSyncWasLive: Boolean = false,
    isSyncingRates: Boolean = false,
    onRefreshRates: () -> Unit = {},
    onAddCustomCategory: (name: String, type: TransactionType) -> String,
    onDeleteCustomCategory: (id: String) -> Unit,
    onSave: (
        existingId: Long,
        title: String,
        originalAmount: Double,
        currencyCode: String,
        type: TransactionType,
        categoryId: String,
        paymentMethod: PaymentMethod,
        timestampMillis: Long,
        note: String,
        profileId: String
    ) -> Unit,
    onDelete: ((Long) -> Unit)?,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val financeColors = LocalFinanceColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var type by remember { mutableStateOf(existing?.transactionType ?: TransactionType.EXPENSE) }
    var amountText by remember {
        mutableStateOf(
            if (existing != null) {
                if (existing.amountOriginal % 1.0 == 0.0) existing.amountOriginal.toLong().toString()
                else existing.amountOriginal.toString()
            } else ""
        )
    }
    var currencyCode by remember { mutableStateOf(existing?.currencyCode ?: defaultCurrencyCode) }
    var title by remember { mutableStateOf(existing?.title ?: "") }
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
    var timestampMillis by remember { mutableLongStateOf(existing?.timestampMillis ?: System.currentTimeMillis()) }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val categories = CategoryCatalog.forType(type, customCategories)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (existing == null) strings.addTransaction else strings.editTransaction,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (existing != null && onDelete != null) {
                    TextButton(
                        onClick = {
                            onDelete(existing.id)
                            onDismiss()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = strings.delete,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.delete, color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            // Type Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(TransactionType.EXPENSE, TransactionType.INCOME).forEach { txType ->
                    val selected = type == txType
                    val activeColor = if (txType == TransactionType.INCOME) financeColors.income else financeColors.expense
                    Surface(
                        onClick = {
                            type = txType
                            val nextCategories = CategoryCatalog.forType(txType, customCategories)
                            if (nextCategories.none { it.id == categoryId }) {
                                categoryId = nextCategories.first().id
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) activeColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (selected) BorderStroke(1.5.dp, activeColor) else null,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("tx_type_${txType.name.lowercase()}")
                    ) {
                        Text(
                            text = if (txType == TransactionType.INCOME) strings.income else strings.expense,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp)
                        )
                    }
                }
            }

            // Amount Input
            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    errorMessage = null
                },
                label = { Text("${strings.amountLabel} ($currencyCode)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_amount_input")
            )

            // Live DataStore-Backed Currency Conversion Card
            val parsedPreview = amountText.toDoubleOrNull()
            val showConversionCard = !currencyCode.equals("LKR", ignoreCase = true) ||
                !currencyCode.equals(defaultCurrencyCode, ignoreCase = true)
            if (showConversionCard) {
                val targetCode = if (currencyCode.equals(defaultCurrencyCode, ignoreCase = true)) {
                    "LKR"
                } else {
                    defaultCurrencyCode
                }
                val directRate = SupportedCurrencies.exchangeRateBetween(
                    fromCurrencyCode = currencyCode,
                    toCurrencyCode = targetCode,
                    ratesLkrPerUnit = ratesLkrPerUnit
                )
                val targetSpec = SupportedCurrencies.byCode(targetCode)
                val rateLabel = "1 $currencyCode = ${
                    SupportedCurrencies.formatRawCurrency(directRate, targetSpec, strings.language)
                }"

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, financeColors.accent.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tx_conversion_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CurrencyExchange,
                                    contentDescription = null,
                                    tint = financeColors.accentText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = rateLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = financeColors.accentText
                                )
                            }

                            if (parsedPreview != null && parsedPreview > 0.0) {
                                val convertedPrimary = SupportedCurrencies.convertBetween(
                                    amount = parsedPreview,
                                    fromCurrencyCode = currencyCode,
                                    toCurrencyCode = targetCode,
                                    ratesLkrPerUnit = ratesLkrPerUnit
                                )
                                val primaryFormatted = SupportedCurrencies.formatRawCurrency(
                                    amount = convertedPrimary,
                                    spec = targetSpec,
                                    language = strings.language
                                )
                                Text(
                                    text = "≈ $primaryFormatted",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.testTag("tx_converted_amount_text")
                                )

                                if (!currencyCode.equals("LKR", ignoreCase = true) && !targetCode.equals("LKR", ignoreCase = true)) {
                                    val lkrNormalized = SupportedCurrencies.convertToLkr(parsedPreview, currencyCode, ratesLkrPerUnit)
                                    Text(
                                        text = "≈ ${SupportedCurrencies.formatRawCurrency(lkrNormalized, SupportedCurrencies.LKR, strings.language)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                Text(
                                    text = if (lastSyncWasLive) strings.rateAttribution else strings.usingOfflineRates,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(
                            onClick = onRefreshRates,
                            enabled = !isSyncingRates,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("tx_refresh_rates_button")
                        ) {
                            if (isSyncingRates) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = strings.syncLiveRates,
                                    tint = financeColors.accentText
                                )
                            }
                        }
                    }
                }
            }

            // Entry Currency Selector (FlowRow avoids ModalBottomSheet horizontal gesture lock)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(strings.currencyLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SupportedCurrencies.all.forEach { spec ->
                        FilterChip(
                            selected = currencyCode == spec.code,
                            onClick = { currencyCode = spec.code },
                            label = { Text("${spec.code} ${spec.symbol.trim()}") },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("tx_currency_${spec.code}")
                        )
                    }
                }
            }

            // Title Input
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    errorMessage = null
                },
                label = { Text(strings.titleLabel) },
                placeholder = { Text(strings.titlePlaceholder) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_title_input")
            )

            // Category Selector (FlowRow so all categories + Utility + Add Category are instantly tappable)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(strings.categoryLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        val isCustom = cat.id.startsWith("custom_")
                        FilterChip(
                            selected = categoryId == cat.id,
                            onClick = { categoryId = cat.id },
                            leadingIcon = {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = null,
                                    tint = if (categoryId == cat.id) cat.color else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            trailingIcon = if (isCustom) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = strings.deleteCategory,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable {
                                                if (categoryId == cat.id) {
                                                    categoryId = CategoryCatalog.forType(type).first().id
                                                }
                                                onDeleteCustomCategory(cat.id)
                                            }
                                    )
                                }
                            } else null,
                            label = { Text(cat.displayName(strings.language)) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("tx_category_${cat.id}")
                        )
                    }

                    AssistChip(
                        onClick = { showAddCategoryDialog = true },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(strings.addCategory) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("tx_add_category_chip")
                    )
                }
            }

            // Payment Method Selector (FlowRow avoids ModalBottomSheet horizontal gesture lock)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(strings.paymentMethodLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PaymentMethod.entries.forEach { method ->
                        FilterChip(
                            selected = paymentMethod == method,
                            onClick = { paymentMethod = method },
                            label = { Text(strings.paymentMethodLabel(method)) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("tx_payment_${method.id}")
                        )
                    }
                }
            }

            // Family Member Selector (shown whenever 2+ profiles exist)
            if (userProfiles.size > 1) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(strings.memberLabel, style = MaterialTheme.typography.labelMedium)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        userProfiles.forEach { profile ->
                            FilterChip(
                                selected = selectedProfileId == profile.id,
                                onClick = { selectedProfileId = profile.id },
                                label = { Text(profile.localizedDisplayName(strings)) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("tx_profile_${profile.id}")
                            )
                        }
                    }
                }
            }

            // Date Picker Button
            val dateFormatted = SimpleDateFormat("EEE, dd MMM yyyy", Locale.US).format(Date(timestampMillis))
            OutlinedButton(
                onClick = { showDatePicker = true },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("${strings.dateLabel}: $dateFormatted")
            }

            // Note
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(strings.noteLabel) },
                placeholder = { Text(strings.notePlaceholder) },
                maxLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            errorMessage?.let { err ->
                Text(
                    text = err,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull()
                    when {
                        amount == null || amount <= 0.0 -> errorMessage = strings.validationAmountError
                        title.isBlank() -> errorMessage = strings.validationTitleError
                        else -> {
                            onSave(
                                existing?.id ?: 0L,
                                title,
                                amount,
                                currencyCode,
                                type,
                                categoryId,
                                paymentMethod,
                                timestampMillis,
                                note,
                                selectedProfileId
                            )
                            onDismiss()
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("tx_save_button")
            ) {
                Text(strings.save, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = timestampMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { selected ->
                            timestampMillis = selected
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(strings.cancel)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showAddCategoryDialog) {
        var newCategoryName by remember { mutableStateOf("") }
        var nameError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddCategoryDialog = false },
            title = { Text(strings.addCategory) },
            text = {
                OutlinedTextField(
                    value = newCategoryName,
                    onValueChange = {
                        newCategoryName = it
                        nameError = null
                    },
                    label = { Text(strings.categoryLabel) },
                    placeholder = { Text(strings.customCategoryNameHint) },
                    singleLine = true,
                    isError = nameError != null,
                    supportingText = nameError?.let { err -> { Text(err) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_category_name_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newCategoryName.isBlank()) {
                            nameError = strings.validationTitleError
                        } else {
                            val createdId = onAddCustomCategory(newCategoryName, type)
                            categoryId = createdId
                            showAddCategoryDialog = false
                        }
                    },
                    modifier = Modifier.testTag("save_custom_category_button")
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCategoryDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
