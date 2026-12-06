package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.TransactionEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.ThemePreference
import com.example.ui.FinanceViewModel
import com.example.ui.MessageKey
import com.example.ui.UiEvent
import com.example.ui.components.CurrencyPickerDialog
import com.example.ui.components.FloatingPillBottomBar
import com.example.ui.components.LanguagePickerDialog
import com.example.ui.components.ProfileEditorDialog
import com.example.ui.components.ProfilePickerDialog
import com.example.ui.components.ProfileSwitcherStrip
import com.example.ui.components.RupiyalSathaTopBar
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.BrandedSplashScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.LedgerScreen
import com.example.ui.screens.PlanScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TransactionInputScreen
import com.example.ui.theme.MintAccentLight
import com.example.ui.theme.RupiyalSathaTheme
import kotlinx.coroutines.launch

enum class MainDestination(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", Icons.Rounded.Home, Icons.Outlined.Home),
    LEDGER("ledger", Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong),
    ANALYTICS("analytics", Icons.Rounded.Analytics, Icons.Outlined.Analytics),
    PLAN("plan", Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet)
}

class MainActivity : ComponentActivity() {
    private val viewModel: FinanceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RupiyalSathaApp(
                activity = this,
                viewModel = viewModel
            )
        }
    }
}

@Composable
fun RupiyalSathaApp(
    activity: ComponentActivity? = null,
    viewModel: FinanceViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(uiState.preferences.language) {
        stringsFor(uiState.preferences.language)
    }

    var showSplash by remember { mutableStateOf(true) }
    var currentDestination by remember { mutableStateOf(MainDestination.HOME) }
    var showSettings by remember { mutableStateOf(false) }
    var showGuide by remember { mutableStateOf(false) }
    var showCurrencyPicker by remember { mutableStateOf(false) }
    var showLanguagePicker by remember { mutableStateOf(false) }
    var showProfilePicker by remember { mutableStateOf(false) }
    var showProfileEditor by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<UserProfileEntity?>(null) }
    var showEditorSheet by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val systemDark = isSystemInDarkTheme()
    val isDarkAppTheme = when (uiState.preferences.themePreference) {
        ThemePreference.SYSTEM -> systemDark
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }
    val useDarkSystemBars = isDarkAppTheme

    SideEffect {
        activity?.enableEdgeToEdge(
            statusBarStyle = if (useDarkSystemBars) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            },
            navigationBarStyle = if (useDarkSystemBars) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            }
        )
    }

    // SAF Document Launchers (zero broad storage permissions needed)
    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                runCatching {
                    val csv = viewModel.buildCsvExport()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(csv.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot open stream")
                }.onSuccess {
                    viewModel.notifyExportSuccess()
                }.onFailure {
                    viewModel.notifyActionFailed()
                }
            }
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                runCatching {
                    val json = viewModel.buildJsonBackup()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot open stream")
                }.onSuccess {
                    viewModel.notifyExportSuccess()
                }.onFailure {
                    viewModel.notifyActionFailed()
                }
            }
        }
    }

    val restoreJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: error("Cannot read file")
                }.onSuccess { json ->
                    viewModel.restoreBackupFromJson(json)
                }.onFailure {
                    viewModel.notifyActionFailed()
                }
            }
        }
    }

    LaunchedEffect(strings) {
        viewModel.events.collect { event ->
            if (event is UiEvent.ShowMessage) {
                val msg = when (event.messageKey) {
                    MessageKey.SAVED -> strings.msgSaved
                    MessageKey.DELETED -> strings.msgDeleted
                    MessageKey.RATES_UPDATED -> strings.msgRatesUpdated
                    MessageKey.RATES_OFFLINE -> strings.msgRatesOffline
                    MessageKey.EXPORT_SUCCESS -> if (event.detail.isNotBlank()) {
                        strings.savedToFolderTemplate.replace("{path}", event.detail)
                    } else {
                        strings.msgExportSuccess
                    }
                    MessageKey.RESTORE_SUCCESS -> strings.msgRestoreSuccess
                    MessageKey.ACTION_FAILED -> strings.msgActionFailed
                    MessageKey.REMINDER_ENABLED -> strings.msgReminderEnabled
                }
                snackbarHostState.showSnackbar(msg)
            }
        }
    }

    val layoutDirection = if (uiState.preferences.language.isRtl) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    CompositionLocalProvider(
        LocalAppStrings provides strings,
        LocalLayoutDirection provides layoutDirection
    ) {
        RupiyalSathaTheme(
            themePreference = uiState.preferences.themePreference,
            language = uiState.preferences.language
        ) {
            when {
                showSplash -> {
                    BrandedSplashScreen(
                        onSplashFinished = { showSplash = false },
                        isDarkTheme = isDarkAppTheme
                    )
                }

                showGuide -> {
                    GuideScreen(
                        onBack = { showGuide = false },
                        onOpenSettings = {
                            showGuide = false
                            showSettings = true
                        }
                    )
                }

                showSettings -> {
                    SettingsScreen(
                        uiState = uiState,
                        onBack = { showSettings = false },
                        onOpenLanguagePicker = { showLanguagePicker = true },
                        onOpenProfilePicker = { showProfilePicker = true },
                        onSelectTheme = viewModel::setThemePreference,
                        onOpenCurrencyPicker = { showCurrencyPicker = true },
                        onOpenGuide = {
                            showSettings = false
                            showGuide = true
                        },
                        onToggleAutoSync = viewModel::setAutoFetchRates,
                        onSyncRatesNow = viewModel::syncRatesNow,
                        onSaveCustomRate = viewModel::saveCustomRate,
                        onToggleDailyReminder = viewModel::updateReminderSettings,
                        onSendTestReminder = viewModel::sendTestReminder,
                        onPermissionNeeded = { msg ->
                            coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                        },
                        onExportCsvToFolder = viewModel::exportProfileCsvToDeviceFolder,
                        onExportJsonToFolder = viewModel::exportProfileJsonToDeviceFolder,
                        onPickCsvFolder = {
                            exportCsvLauncher.launch(viewModel.buildExportFileName("csv"))
                        },
                        onPickJsonFolder = {
                            exportJsonLauncher.launch(viewModel.buildExportFileName("json"))
                        },
                        onRestoreJson = {
                            restoreJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                        },
                        onClearAllData = viewModel::clearAllLocalData
                    )
                }

                showEditorSheet -> {
                    TransactionInputScreen(
                        existing = editingTransaction,
                        defaultCurrencyCode = uiState.preferences.displayCurrency,
                        ratesLkrPerUnit = uiState.ratesLkrPerUnit,
                        customCategories = uiState.customCategories,
                        userProfiles = uiState.userProfiles,
                        activeProfileId = uiState.activeProfileId,
                        lastSyncWasLive = uiState.preferences.lastSyncWasLive,
                        isSyncingRates = uiState.isSyncingRates,
                        onRefreshRates = viewModel::syncRatesNow,
                        onAddCustomCategory = viewModel::addCustomCategory,
                        onDeleteCustomCategory = viewModel::deleteCustomCategory,
                        onSave = viewModel::saveTransaction,
                        onDelete = viewModel::deleteTransaction,
                        onBack = {
                            showEditorSheet = false
                            editingTransaction = null
                        }
                    )
                }

                else -> {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val useNavRail = maxWidth >= 700.dp

                        Scaffold(
                            contentWindowInsets = WindowInsets.safeDrawing,
                            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                            topBar = {
                                RupiyalSathaTopBar(
                                    displayCurrencyCode = uiState.preferences.displayCurrency,
                                    language = uiState.preferences.language,
                                    onCurrencyClick = { showCurrencyPicker = true },
                                    onLanguageClick = { showLanguagePicker = true },
                                    onGuideClick = { showGuide = true },
                                    onSettingsClick = { showSettings = true }
                                )
                            },
                            bottomBar = {
                                if (!useNavRail) {
                                    FloatingPillBottomBar(
                                        currentDestination = currentDestination,
                                        labelFor = { dest -> destinationLabel(dest, strings) },
                                        onSelect = { currentDestination = it }
                                    )
                                }
                            },
                            floatingActionButton = {
                                FloatingActionButton(
                                    onClick = {
                                        editingTransaction = null
                                        showEditorSheet = true
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    containerColor = MintAccentLight,
                                    contentColor = Color.White,
                                    modifier = Modifier.testTag("add_transaction_fab")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = strings.addTransaction
                                    )
                                }
                            }
                        ) { innerPadding ->
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                if (useNavRail) {
                                    NavigationRail {
                                        MainDestination.entries.forEach { dest ->
                                            val selected = currentDestination == dest
                                            val label = destinationLabel(dest, strings)
                                            NavigationRailItem(
                                                selected = selected,
                                                onClick = { currentDestination = dest },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                        contentDescription = label
                                                    )
                                                },
                                                label = { Text(label) }
                                            )
                                        }
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    ProfileSwitcherStrip(
                                        profiles = uiState.userProfiles,
                                        activeProfileId = uiState.activeProfileId,
                                        onSelectProfile = viewModel::setActiveProfile,
                                        onAddProfileClick = {
                                            editingProfile = null
                                            showProfileEditor = true
                                        },
                                        onManageProfilesClick = { showProfilePicker = true }
                                    )

                                    when (currentDestination) {
                                        MainDestination.HOME -> DashboardScreen(
                                            uiState = uiState,
                                            onSelectTimeframe = viewModel::setTimeframe,
                                            onStepPeriod = viewModel::stepPeriod,
                                            onResetToday = viewModel::resetToToday,
                                            onEditTransaction = { tx ->
                                                editingTransaction = tx
                                                showEditorSheet = true
                                            },
                                            onViewAllTransactions = { currentDestination = MainDestination.LEDGER },
                                            onOpenBudgets = { currentDestination = MainDestination.PLAN },
                                            onLogRecurringNow = viewModel::logRecurringNow
                                        )

                                        MainDestination.LEDGER -> LedgerScreen(
                                            uiState = uiState,
                                            onSelectTimeframe = viewModel::setTimeframe,
                                            onStepPeriod = viewModel::stepPeriod,
                                            onResetToday = viewModel::resetToToday,
                                            onSearchQueryChange = viewModel::setSearchQuery,
                                            onSelectTypeFilter = viewModel::setLedgerTypeFilter,
                                            onSelectCategoryFilter = viewModel::setLedgerCategoryFilter,
                                            onClearFilters = viewModel::clearLedgerFilters,
                                            onEditTransaction = { tx ->
                                                editingTransaction = tx
                                                showEditorSheet = true
                                            },
                                            onDeleteTransaction = viewModel::deleteTransaction
                                        )

                                        MainDestination.ANALYTICS -> AnalyticsScreen(
                                            uiState = uiState,
                                            onSelectTimeframe = viewModel::setTimeframe,
                                            onStepPeriod = viewModel::stepPeriod,
                                            onResetToday = viewModel::resetToToday
                                        )

                                        MainDestination.PLAN -> PlanScreen(
                                            uiState = uiState,
                                            onSaveBudget = viewModel::saveBudget,
                                            onDeleteBudget = viewModel::deleteBudget,
                                            onSaveRecurringRule = viewModel::saveRecurringRule,
                                            onToggleRecurringActive = viewModel::toggleRecurringRuleActive,
                                            onDeleteRecurringRule = viewModel::deleteRecurringRule,
                                            onLogRecurringNow = viewModel::logRecurringNow,
                                            onSaveSavingsGoal = viewModel::saveSavingsGoal,
                                            onContributeToSavingsGoal = viewModel::contributeToSavingsGoal,
                                            onDeleteSavingsGoal = viewModel::deleteSavingsGoal,
                                            onToggleDailyReminder = viewModel::updateReminderSettings,
                                            onSendTestReminder = viewModel::sendTestReminder,
                                            onPermissionNeeded = { msg ->
                                                coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                                            },
                                            onSavePredefinedBudget = viewModel::savePredefinedMonthlyBudget,
                                            onCheckBudgetAlertsNow = viewModel::checkActiveProfileBudgetAlertNow
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (showLanguagePicker) {
                LanguagePickerDialog(
                    selectedLanguage = uiState.preferences.language,
                    onSelectLanguage = viewModel::setLanguage,
                    onDismiss = { showLanguagePicker = false }
                )
            }

            if (showCurrencyPicker) {
                CurrencyPickerDialog(
                    selectedCode = uiState.preferences.displayCurrency,
                    ratesLkrPerUnit = uiState.ratesLkrPerUnit,
                    isSyncing = uiState.isSyncingRates,
                    lastSyncWasLive = uiState.preferences.lastSyncWasLive,
                    onSelectCurrency = viewModel::setDisplayCurrency,
                    onSyncRates = viewModel::syncRatesNow,
                    onDismiss = { showCurrencyPicker = false }
                )
            }

            if (showProfilePicker) {
                ProfilePickerDialog(
                    profiles = uiState.userProfiles,
                    activeProfileId = uiState.activeProfileId,
                    onSelectProfile = viewModel::setActiveProfile,
                    onAddProfile = {
                        showProfilePicker = false
                        editingProfile = null
                        showProfileEditor = true
                    },
                    onEditProfile = { profile ->
                        showProfilePicker = false
                        editingProfile = profile
                        showProfileEditor = true
                    },
                    onDeleteProfile = viewModel::deleteUserProfile,
                    onDismiss = { showProfilePicker = false }
                )
            }

            if (showProfileEditor) {
                ProfileEditorDialog(
                    existing = editingProfile,
                    onSave = viewModel::saveUserProfile,
                    onDismiss = {
                        showProfileEditor = false
                        editingProfile = null
                    }
                )
            }
        }
    }
}

private fun destinationLabel(
    dest: MainDestination,
    strings: AppStrings
): String = when (dest) {
    MainDestination.HOME -> strings.navHome
    MainDestination.LEDGER -> strings.navLedger
    MainDestination.ANALYTICS -> strings.navAnalytics
    MainDestination.PLAN -> strings.navPlan
}
