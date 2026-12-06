package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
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
fun TransactionInputScreen(
    existing: TransactionEntity?,
    defaultCurrencyCode: String,
    ratesLkrPerUnit: Map<String, Double>,
    customCategories: List<CustomCategoryEntity>,
    userProfiles: List<UserProfileEntity>,
    activeProfileId: String,
    lastSyncWasLive: Boolean,
    isSyncingRates: Boolean,
    onRefreshRates: () -> Unit,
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
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val strings = LocalAppStrings.current
    val financeColors = LocalFinanceColors.current

    var type by remember(existing?.id) {
        mutableStateOf(existing?.transactionType ?: TransactionType.EXPENSE)
    }
    var amountText by remember(existing?.id) {
        mutableStateOf(
            if (existing != null) {
                if (existing.amountOriginal % 1.0 == 0.0) existing.amountOriginal.toLong().toString()
                else existing.amountOriginal.toString()
            } else ""
        )
    }
    var currencyCode by remember(existing?.id) {
        mutableStateOf(existing?.currencyCode ?: defaultCurrencyCode)
    }
    var title by remember(existing?.id) {
        mutableStateOf(existing?.title ?: "")
    }
    var categoryId by remember(existing?.id) {
        mutableStateOf(
            existing?.categoryId ?: CategoryCatalog.forType(type, customCategories).first().id
        )
    }
    var paymentMethod by remember(existing?.id) {
        mutableStateOf(existing?.let { PaymentMethod.fromId(it.paymentMethod) } ?: PaymentMethod.CASH)
    }
    var selectedProfileId by remember(existing?.id) {
        mutableStateOf(
            existing?.profileId
                ?: if (activeProfileId == ProfileIds.ALL) ProfileIds.DEFAULT_ME else activeProfileId
        )
    }
    var timestampMillis by remember(existing?.id) {
        mutableLongStateOf(existing?.timestampMillis ?: System.currentTimeMillis())
    }
    var note by remember(existing?.id) {
        mutableStateOf(existing?.note ?: "")
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val categories = CategoryCatalog.forType(type, customCategories)
    val parsedAmount = amountText.toDoubleOrNull()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("transaction_input_screen"),
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (existing == null) strings.addTransaction else strings.editTransaction,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("tx_screen_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.cancel
                        )
                    }
                },
                actions = {
                    if (existing != null && onDelete != null) {
                        IconButton(
                            onClick = {
                                onDelete(existing.id)
                                onBack()
                            },
                            modifier = Modifier.testTag("tx_screen_delete_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = strings.delete,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = financeColors.cardBorder.copy(alpha = 0.6f))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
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
                                        onBack()
                                    }
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("tx_save_button")
                        ) {
                            Text(
                                text = strings.save,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Expense / Income Segmented Toggle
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

            // 2. Amount + Currency Selection + Real-Time Conversion Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, financeColors.cardBorder.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = {
                            amountText = it
                            errorMessage = null
                        },
                        label = { Text("${strings.amountLabel} ($currencyCode)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tx_amount_input")
                    )

                    // Real-Time DataStore-Backed Currency Conversion Panel
                    val targetCode = when {
                        !currencyCode.equals(defaultCurrencyCode, ignoreCase = true) -> defaultCurrencyCode
                        !currencyCode.equals("LKR", ignoreCase = true) -> "LKR"
                        else -> "USD"
                    }
                    val targetSpec = SupportedCurrencies.byCode(targetCode)
                    val unitRate = SupportedCurrencies.exchangeRateBetween(
                        fromCurrencyCode = currencyCode,
                        toCurrencyCode = targetCode,
                        ratesLkrPerUnit = ratesLkrPerUnit
                    )
                    val rateLabel = "1 $currencyCode = ${
                        SupportedCurrencies.formatRawCurrency(unitRate, targetSpec, strings.language)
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

                                if (parsedAmount != null && parsedAmount > 0.0) {
                                    val convertedPrimary = SupportedCurrencies.convertBetween(
                                        amount = parsedAmount,
                                        fromCurrencyCode = currencyCode,
                                        toCurrencyCode = targetCode,
                                        ratesLkrPerUnit = ratesLkrPerUnit
                                    )
                                    val formattedPrimary = SupportedCurrencies.formatRawCurrency(
                                        amount = convertedPrimary,
                                        spec = targetSpec,
                                        language = strings.language
                                    )
                                    Text(
                                        text = "≈ $formattedPrimary",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.testTag("tx_converted_amount_text")
                                    )

                                    if (!currencyCode.equals("LKR", ignoreCase = true) &&
                                        !targetCode.equals("LKR", ignoreCase = true)
                                    ) {
                                        val lkrEquivalent = SupportedCurrencies.convertToLkr(
                                            originalAmount = parsedAmount,
                                            currencyCode = currencyCode,
                                            ratesLkrPerUnit = ratesLkrPerUnit
                                        )
                                        Text(
                                            text = "≈ ${SupportedCurrencies.formatRawCurrency(lkrEquivalent, SupportedCurrencies.LKR, strings.language)}",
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

                    // Currency Selection FlowRow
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
                }
            }

            // 3. Title & Category Selection Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, financeColors.cardBorder.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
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
                }
            }

            // 4. Date, Payment Method, Family Member & Note Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, financeColors.cardBorder.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val dateFormatted = SimpleDateFormat("EEE, dd MMM yyyy", Locale.US).format(Date(timestampMillis))
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("tx_date_picker_button")
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("${strings.dateLabel}: $dateFormatted")
                    }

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

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text(strings.noteLabel) },
                        placeholder = { Text(strings.notePlaceholder) },
                        maxLines = 2,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tx_note_input")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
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
