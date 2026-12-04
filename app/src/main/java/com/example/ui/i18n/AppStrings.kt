package com.example.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.AppLanguage
import com.example.data.model.FamilyRole
import com.example.data.model.PaymentMethod
import com.example.data.model.RecurringFrequency
import com.example.data.model.ThemePreference
import com.example.data.model.TimeframePeriod

data class AppStrings(
    val language: AppLanguage,
    val appTitle: String,
    val splashTagline: String,
    // Nav
    val navHome: String,
    val navLedger: String,
    val navAnalytics: String,
    val navPlan: String,
    val navGuide: String,
    // Timeframes
    val daily: String,
    val monthly: String,
    val yearly: String,
    // Dashboard
    val netBalance: String,
    val income: String,
    val expenses: String,
    val expense: String,
    val savingsRate: String,
    val recentTransactions: String,
    val viewAll: String,
    val addTransaction: String,
    val editTransaction: String,
    val dueBillsTitle: String,
    val logNow: String,
    val budgetAlertBannerTitle: String,
    val budgetExceededShort: String,
    val budgetWarningShort: String,
    val noTransactionsTitle: String,
    val noTransactionsHint: String,
    // Ledger
    val searchPlaceholder: String,
    val allTypes: String,
    val allCategories: String,
    val clearFilters: String,
    val deleteConfirmTitle: String,
    val deleteConfirmBody: String,
    val delete: String,
    val cancel: String,
    val save: String,
    // Add/Edit Transaction Sheet & Custom Categories
    val titleLabel: String,
    val titlePlaceholder: String,
    val amountLabel: String,
    val currencyLabel: String,
    val categoryLabel: String,
    val addCategory: String,
    val customCategoryNameHint: String,
    val deleteCategory: String,
    val paymentMethodLabel: String,
    val dateLabel: String,
    val noteLabel: String,
    val notePlaceholder: String,
    val validationAmountError: String,
    val validationTitleError: String,
    val originalAmountPrefix: String,
    // Analytics
    val spendingBreakdown: String,
    val trendOverTime: String,
    val smartInsights: String,
    val dailyAverageSpend: String,
    val topCategory: String,
    val transactionCountLabel: String,
    val noAnalyticsData: String,
    val insightTopCategoryTemplate: String,
    val insightNetCashflowTemplate: String,
    // Budgets, Save Up & Recurring
    val budgetsTitle: String,
    val saveUpTab: String,
    val savingsGoalsTitle: String,
    val addSavingsGoal: String,
    val editSavingsGoal: String,
    val goalTitleLabel: String,
    val goalTitlePlaceholder: String,
    val targetAmountLabel: String,
    val savedSoFarLabel: String,
    val contributeAction: String,
    val contributeAmountLabel: String,
    val goalReachedBadge: String,
    val noSavingsGoalsHint: String,
    val reminderToggleLabel: String,
    val reminderToggleDesc: String,
    val reminderTimeLabel: String,
    val reminderNotificationTitle: String,
    val reminderNotificationBody: String,
    val sendTestReminder: String,
    val permissionNeededMsg: String,
    val recurringBillsTitle: String,
    val setBudget: String,
    val overallMonthlyBudget: String,
    val monthlyLimit: String,
    val spentLabel: String,
    val remainingLabel: String,
    val overByLabel: String,
    val statusSafe: String,
    val statusNearLimit: String,
    val statusExceeded: String,
    val addRecurring: String,
    val editRecurring: String,
    val frequencyLabel: String,
    val nextDueLabel: String,
    val activeLabel: String,
    val pausedLabel: String,
    val dueNowBadge: String,
    val noBudgetsHint: String,
    val noRecurringHint: String,
    // Settings & Backup
    val settingsTitle: String,
    val languageLabel: String,
    val displayCurrencyLabel: String,
    val exchangeRateSection: String,
    val syncLiveRates: String,
    val syncingRates: String,
    val autoSyncRatesTitle: String,
    val autoSyncRatesDesc: String,
    val lastUpdatedLive: String,
    val usingOfflineRates: String,
    val editRateLabel: String,
    val rateAttribution: String,
    val themeLabel: String,
    val themeSystem: String,
    val themeLight: String,
    val themeDark: String,
    val backupSectionTitle: String,
    val backupSectionDesc: String,
    val exportCsv: String,
    val exportJsonBackup: String,
    val restoreJsonBackup: String,
    val clearAllData: String,
    val clearAllConfirmBody: String,
    // Guide
    val guideTitle: String,
    val guideSubtitle: String,
    val guideSections: List<GuideSection>,
    // Messages
    val msgSaved: String,
    val msgDeleted: String,
    val msgRatesUpdated: String,
    val msgRatesOffline: String,
    val msgExportSuccess: String,
    val msgRestoreSuccess: String,
    val msgActionFailed: String,
    val msgReminderEnabled: String,
    // Family Profiles
    val profilesTitle: String,
    val allFamilyLabel: String,
    val switchProfileTitle: String,
    val addProfileAction: String,
    val editProfileTitle: String,
    val profileNameLabel: String,
    val profileNameHint: String,
    val profileRoleLabel: String,
    val profileColorLabel: String,
    val memberLabel: String,
    val deleteProfileConfirm: String,
    // Budget Threshold Service & Profile Local Folder Export
    val budgetAlertNotificationTitleTemplate: String,
    val budgetAlertWarningBodyTemplate: String,
    val budgetAlertExceededBodyTemplate: String,
    val defaultBudgetThresholdLabel: String,
    val saveCsvToFolder: String,
    val saveJsonToFolder: String,
    val chooseOtherFolder: String,
    val localOnlyBadge: String,
    val activeProfileExportTemplate: String,
    val savedToFolderTemplate: String,
    val checkBudgetAlertsAction: String
) {
    fun timeframeLabel(period: TimeframePeriod): String = when (period) {
        TimeframePeriod.DAILY -> daily
        TimeframePeriod.MONTHLY -> monthly
        TimeframePeriod.YEARLY -> yearly
    }

    fun insightTopCategory(categoryName: String, percent: Int): String =
        insightTopCategoryTemplate
            .replace("{cat}", categoryName)
            .replace("{pct}", percent.toString())

    fun insightNetCashflow(savedAmount: String, percent: Int): String =
        insightNetCashflowTemplate
            .replace("{amount}", savedAmount)
            .replace("{pct}", percent.toString())

    fun paymentMethodLabel(method: PaymentMethod): String = when (method) {
        PaymentMethod.CASH -> when (language) {
            AppLanguage.SINHALA -> "මුදල් (Cash)"
            AppLanguage.TAMIL -> "பணம் (Cash)"
            AppLanguage.FRENCH -> "Espèces"
            AppLanguage.GERMAN -> "Bargeld"
            AppLanguage.SPANISH -> "Efectivo"
            AppLanguage.ITALIAN -> "Contanti"
            AppLanguage.ARABIC -> "نقداً"
            AppLanguage.JAPANESE -> "現金"
            AppLanguage.ENGLISH -> "Cash"
        }
        PaymentMethod.CARD -> when (language) {
            AppLanguage.SINHALA -> "බැංකු කාඩ්පත"
            AppLanguage.TAMIL -> "வங்கி அட்டை"
            AppLanguage.FRENCH -> "Carte bancaire"
            AppLanguage.GERMAN -> "Bankkarte"
            AppLanguage.SPANISH -> "Tarjeta"
            AppLanguage.ITALIAN -> "Carta"
            AppLanguage.ARABIC -> "بطاقة بنكية"
            AppLanguage.JAPANESE -> "カード"
            AppLanguage.ENGLISH -> "Bank Card"
        }
        PaymentMethod.LANKA_QR -> when (language) {
            AppLanguage.SINHALA -> "ලංකා QR / ඩිජිටල්"
            AppLanguage.TAMIL -> "லங்கா QR / டிஜிட்டல்"
            AppLanguage.FRENCH -> "QR / Numérique"
            AppLanguage.GERMAN -> "QR / Digital"
            AppLanguage.SPANISH -> "QR / Digital"
            AppLanguage.ITALIAN -> "QR / Digitale"
            AppLanguage.ARABIC -> "QR / رقمي"
            AppLanguage.JAPANESE -> "QR・電子決済"
            AppLanguage.ENGLISH -> "LankaQR / Digital"
        }
        PaymentMethod.BANK_TRANSFER -> when (language) {
            AppLanguage.SINHALA -> "බැංකු හුවමාරුව"
            AppLanguage.TAMIL -> "வங்கி பரிமாற்றம்"
            AppLanguage.FRENCH -> "Virement"
            AppLanguage.GERMAN -> "Überweisung"
            AppLanguage.SPANISH -> "Transferencia"
            AppLanguage.ITALIAN -> "Bonifico"
            AppLanguage.ARABIC -> "تحويل بنكي"
            AppLanguage.JAPANESE -> "銀行振込"
            AppLanguage.ENGLISH -> "Bank Transfer"
        }
    }

    fun frequencyLabel(freq: RecurringFrequency): String = when (freq) {
        RecurringFrequency.WEEKLY -> when (language) {
            AppLanguage.SINHALA -> "සතිපතා"
            AppLanguage.TAMIL -> "வாராந்திர"
            AppLanguage.FRENCH -> "Hebdomadaire"
            AppLanguage.GERMAN -> "Wöchentlich"
            AppLanguage.SPANISH -> "Semanal"
            AppLanguage.ITALIAN -> "Settimanale"
            AppLanguage.ARABIC -> "أسبوعي"
            AppLanguage.JAPANESE -> "毎週"
            AppLanguage.ENGLISH -> "Weekly"
        }
        RecurringFrequency.MONTHLY -> monthly
        RecurringFrequency.YEARLY -> yearly
    }

    fun themeOptionLabel(pref: ThemePreference): String = when (pref) {
        ThemePreference.SYSTEM -> themeSystem
        ThemePreference.LIGHT -> themeLight
        ThemePreference.DARK -> themeDark
    }

    fun roleLabel(role: FamilyRole): String = when (role) {
        FamilyRole.ME -> when (language) {
            AppLanguage.SINHALA -> "මම"
            AppLanguage.TAMIL -> "நான்"
            AppLanguage.FRENCH -> "Moi"
            AppLanguage.GERMAN -> "Ich"
            AppLanguage.SPANISH -> "Yo"
            AppLanguage.ITALIAN -> "Io"
            AppLanguage.ARABIC -> "أنا"
            AppLanguage.JAPANESE -> "自分"
            AppLanguage.ENGLISH -> "Me"
        }
        FamilyRole.HUSBAND -> when (language) {
            AppLanguage.SINHALA -> "ස්වාමිපුරුෂයා"
            AppLanguage.TAMIL -> "கணவர்"
            AppLanguage.FRENCH -> "Mari"
            AppLanguage.GERMAN -> "Ehemann"
            AppLanguage.SPANISH -> "Esposo"
            AppLanguage.ITALIAN -> "Marito"
            AppLanguage.ARABIC -> "الزوج"
            AppLanguage.JAPANESE -> "夫"
            AppLanguage.ENGLISH -> "Husband"
        }
        FamilyRole.WIFE -> when (language) {
            AppLanguage.SINHALA -> "බිරිඳ"
            AppLanguage.TAMIL -> "மனைவி"
            AppLanguage.FRENCH -> "Épouse"
            AppLanguage.GERMAN -> "Ehefrau"
            AppLanguage.SPANISH -> "Esposa"
            AppLanguage.ITALIAN -> "Moglie"
            AppLanguage.ARABIC -> "الزوجة"
            AppLanguage.JAPANESE -> "妻"
            AppLanguage.ENGLISH -> "Wife"
        }
        FamilyRole.CHILD -> when (language) {
            AppLanguage.SINHALA -> "දරුවා"
            AppLanguage.TAMIL -> "குழந்தை"
            AppLanguage.FRENCH -> "Enfant"
            AppLanguage.GERMAN -> "Kind"
            AppLanguage.SPANISH -> "Hijo/a"
            AppLanguage.ITALIAN -> "Figlio/a"
            AppLanguage.ARABIC -> "الطفل"
            AppLanguage.JAPANESE -> "子ども"
            AppLanguage.ENGLISH -> "Child"
        }
        FamilyRole.COUSIN -> when (language) {
            AppLanguage.SINHALA -> "ඥාති"
            AppLanguage.TAMIL -> "உறவினர்"
            AppLanguage.FRENCH -> "Cousin(e)"
            AppLanguage.GERMAN -> "Cousin/e"
            AppLanguage.SPANISH -> "Primo/a"
            AppLanguage.ITALIAN -> "Cugino/a"
            AppLanguage.ARABIC -> "قريب"
            AppLanguage.JAPANESE -> "いとこ"
            AppLanguage.ENGLISH -> "Cousin"
        }
        FamilyRole.CUSTOM -> when (language) {
            AppLanguage.SINHALA -> "වෙනත්"
            AppLanguage.TAMIL -> "மற்றவர்"
            AppLanguage.FRENCH -> "Autre"
            AppLanguage.GERMAN -> "Sonstige"
            AppLanguage.SPANISH -> "Otro"
            AppLanguage.ITALIAN -> "Altro"
            AppLanguage.ARABIC -> "آخر"
            AppLanguage.JAPANESE -> "その他"
            AppLanguage.ENGLISH -> "Other"
        }
    }
}

data class GuideSection(
    val title: String,
    val summary: String,
    val steps: List<String>
)

val LocalAppStrings = staticCompositionLocalOf { englishStrings() }

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.ENGLISH -> englishStrings()
    AppLanguage.SINHALA -> sinhalaStrings()
    AppLanguage.TAMIL -> tamilStrings()
    AppLanguage.FRENCH -> frenchStrings()
    AppLanguage.GERMAN -> germanStrings()
    AppLanguage.SPANISH -> spanishStrings()
    AppLanguage.ITALIAN -> italianStrings()
    AppLanguage.ARABIC -> arabicStrings()
    AppLanguage.JAPANESE -> japaneseStrings()
}

fun englishStrings(): AppStrings = AppStrings(
    language = AppLanguage.ENGLISH,
    appTitle = "Rupiyal Satha",
    splashTagline = "Personal Money & Expense Tracker",
    navHome = "Home",
    navLedger = "Ledger",
    navAnalytics = "Analytics",
    navPlan = "Plan",
    navGuide = "User Guide",
    daily = "Daily",
    monthly = "Monthly",
    yearly = "Yearly",
    netBalance = "Net Balance",
    income = "Income",
    expenses = "Expenses",
    expense = "Expense",
    savingsRate = "Savings",
    recentTransactions = "Recent Activity",
    viewAll = "View All",
    addTransaction = "Add Entry",
    editTransaction = "Edit Entry",
    dueBillsTitle = "Due & Upcoming Bills",
    logNow = "Log Now",
    budgetAlertBannerTitle = "Budget Watch",
    budgetExceededShort = "exceeded",
    budgetWarningShort = "near limit",
    noTransactionsTitle = "No entries for this period yet",
    noTransactionsHint = "Tap the green + button below to record an expense or income in LKR, EUR, USD, or any supported currency.",
    searchPlaceholder = "Search title, category, or note...",
    allTypes = "All",
    allCategories = "All Categories",
    clearFilters = "Clear",
    deleteConfirmTitle = "Delete Entry?",
    deleteConfirmBody = "This will permanently remove the entry from your device.",
    delete = "Delete",
    cancel = "Cancel",
    save = "Save",
    titleLabel = "Title / Description",
    titlePlaceholder = "e.g., Groceries, Lunch, Salary",
    amountLabel = "Amount",
    currencyLabel = "Entry Currency",
    categoryLabel = "Category",
    addCategory = "Add Category",
    customCategoryNameHint = "e.g., Internet, Pets, Tuition",
    deleteCategory = "Delete Category",
    paymentMethodLabel = "Payment Method",
    dateLabel = "Date",
    noteLabel = "Optional Note",
    notePlaceholder = "Add receipt reference or remarks...",
    validationAmountError = "Please enter an amount greater than 0",
    validationTitleError = "Please enter a short title",
    originalAmountPrefix = "Orig:",
    spendingBreakdown = "Category Breakdown",
    trendOverTime = "Cashflow Trend",
    smartInsights = "Spending Insights",
    dailyAverageSpend = "Daily Avg Spend",
    topCategory = "Top Category",
    transactionCountLabel = "Total Entries",
    noAnalyticsData = "Add expenses or income in this period to unlock interactive charts and insights.",
    insightTopCategoryTemplate = "{cat} accounts for {pct}% of your spending in this period.",
    insightNetCashflowTemplate = "Net cashflow stands at {amount} ({pct}% savings rate).",
    budgetsTitle = "Budgets",
    saveUpTab = "Save Up",
    savingsGoalsTitle = "Save-Up Goals",
    addSavingsGoal = "New Save-Up Goal",
    editSavingsGoal = "Edit Save-Up Goal",
    goalTitleLabel = "Goal Name",
    goalTitlePlaceholder = "e.g., Emergency Fund, New Bike, Europe Trip",
    targetAmountLabel = "Target Amount",
    savedSoFarLabel = "Saved So Far",
    contributeAction = "+ Add Savings",
    contributeAmountLabel = "Deposit Amount",
    goalReachedBadge = "Goal Reached",
    noSavingsGoalsHint = "Create a savings goal to track progress and receive daily notification reminders to save up.",
    reminderToggleLabel = "Daily Save-Up & Expense Reminders",
    reminderToggleDesc = "Get a gentle notification reminder every day at 8:00 PM to log expenses and grow your savings.",
    reminderTimeLabel = "Scheduled daily at 8:00 PM",
    reminderNotificationTitle = "Rupiyal Satha • Daily Check-In",
    reminderNotificationBody = "Take 10 seconds to log today's expenses and add to your Save-Up goals!",
    sendTestReminder = "Test Alert",
    permissionNeededMsg = "Allow notification permission to enable daily reminders.",
    recurringBillsTitle = "Recurring",
    setBudget = "Set Budget",
    overallMonthlyBudget = "Overall Monthly Budget",
    monthlyLimit = "Monthly Limit",
    spentLabel = "Spent",
    remainingLabel = "Left",
    overByLabel = "Over by",
    statusSafe = "On Track",
    statusNearLimit = "Near Limit (80%+)",
    statusExceeded = "Exceeded",
    addRecurring = "Add Recurring",
    editRecurring = "Edit Recurring",
    frequencyLabel = "Repeat Cycle",
    nextDueLabel = "Next Due",
    activeLabel = "Active",
    pausedLabel = "Paused",
    dueNowBadge = "Due Now",
    noBudgetsHint = "Set a monthly cap for overall spending or specific categories like Utility & Bills, Food, or Transport.",
    noRecurringHint = "Schedule recurring electricity bills, rent, subscriptions, or monthly salary for one-tap logging.",
    settingsTitle = "Settings & Backup",
    languageLabel = "Language",
    displayCurrencyLabel = "Display Currency",
    exchangeRateSection = "Multi-Currency & Exchange Rates",
    syncLiveRates = "Refresh Live Rates",
    syncingRates = "Syncing...",
    autoSyncRatesTitle = "Auto-update rates when online",
    autoSyncRatesDesc = "Fetches public currency rates on launch; uses cached rates when offline.",
    lastUpdatedLive = "Live rates synced:",
    usingOfflineRates = "Using cached / built-in offline rates",
    editRateLabel = "Custom 1 unit = LKR rate",
    rateAttribution = "Live FX lookup via ExchangeRate-API",
    themeLabel = "Appearance",
    themeSystem = "System",
    themeLight = "Light",
    themeDark = "Dark",
    backupSectionTitle = "Backup & Spreadsheet Export",
    backupSectionDesc = "Your records stay privately on your phone. Export CSV spreadsheets or JSON backups anytime to keep a copy or switch phones.",
    exportCsv = "Export CSV Spreadsheet",
    exportJsonBackup = "Export JSON Backup",
    restoreJsonBackup = "Restore JSON Backup",
    clearAllData = "Erase All Data",
    clearAllConfirmBody = "This erases every transaction, budget, savings goal, and recurring rule on this device.",
    guideTitle = "How to Use Rupiyal Satha",
    guideSubtitle = "Quick walkthrough for Sri Lanka & global users",
    guideSections = listOf(
        GuideSection(
            title = "1. Track Daily, Monthly & Yearly Expenses",
            summary = "Switch horizons effortlessly from the top bar.",
            steps = listOf(
                "Tap Daily, Monthly, or Yearly pills at the top of Home, Ledger, or Analytics.",
                "Use the < and > arrows next to the date pill to browse past days, months, or years.",
                "Tap the green + button anywhere to record an Expense or Income—and tap + Add Category to create your own categories."
            )
        ),
        GuideSection(
            title = "2. Multi-Currency for Sri Lanka & Abroad",
            summary = "Enter expenses in LKR, EUR, USD, GBP, and 6 more currencies.",
            steps = listOf(
                "Tap the currency pill (e.g., LKR or EUR) in the top bar or Settings to switch your active display currency.",
                "When adding a transaction, you can record it in the original receipt currency.",
                "Live rates update automatically when online and cache locally for offline travel."
            )
        ),
        GuideSection(
            title = "3. 9-Language Instant Switching",
            summary = "Switch languages anytime without restarting the app.",
            steps = listOf(
                "Tap the language pill at the top-right corner—or open Settings.",
                "Choose English, Sinhala, Tamil, French, German, Spanish, Italian, Arabic, or Japanese."
            )
        ),
        GuideSection(
            title = "4. Budgets, Save-Up Goals & Reminders",
            summary = "Control monthly spending and grow your savings consistently.",
            steps = listOf(
                "Open the Plan tab to switch between Budgets, Save Up goals, and Recurring bills.",
                "Enable Daily Reminders in Save Up or Settings to get a notification reminder every day.",
                "Add recurring utility bills (CEB, Water, Rent) and tap Log Now whenever due."
            )
        ),
        GuideSection(
            title = "5. Private Storage & Easy Backups",
            summary = "Your records stay on your device with portable exports.",
            steps = listOf(
                "Open Settings (gear icon) to export a CSV spreadsheet for Excel/Google Sheets or a JSON backup file.",
                "Use Restore JSON Backup anytime to bring your history back."
            )
        )
    ),
    msgSaved = "Saved",
    msgDeleted = "Entry deleted",
    msgRatesUpdated = "Live currency rates updated",
    msgRatesOffline = "Offline — using cached rates",
    msgExportSuccess = "File exported successfully",
    msgRestoreSuccess = "Backup restored",
    msgActionFailed = "Operation could not be completed",
    msgReminderEnabled = "Daily notification reminders enabled",
    profilesTitle = "Family Profiles",
    allFamilyLabel = "All Family",
    switchProfileTitle = "Switch Family Member",
    addProfileAction = "+ Add Member",
    editProfileTitle = "Edit Family Member",
    profileNameLabel = "Member Name",
    profileNameHint = "e.g., Sarah, Kasun, Maya",
    profileRoleLabel = "Relationship",
    profileColorLabel = "Badge Color",
    memberLabel = "Profile",
    deleteProfileConfirm = "Delete this profile? Their transactions and goals will safely move to Me.",
    budgetAlertNotificationTitleTemplate = "Budget Alert • {profile}",
    budgetAlertWarningBodyTemplate = "{cat} spending exceeded 80% ({pct}% — {spent} / {limit}).",
    budgetAlertExceededBodyTemplate = "{cat} budget exceeded ({pct}% — {spent} / {limit})!",
    defaultBudgetThresholdLabel = "Predefined Monthly Alert Threshold (80%)",
    saveCsvToFolder = "Save Profile CSV to Device Folder",
    saveJsonToFolder = "Save Profile JSON to Device Folder",
    chooseOtherFolder = "Pick Custom Folder",
    localOnlyBadge = "100% On-Device • Zero data leaves phone",
    activeProfileExportTemplate = "Profile: {profile} • {count} transactions",
    savedToFolderTemplate = "Saved locally: {path}",
    checkBudgetAlertsAction = "Check 80% Budget Alert"
)

fun sinhalaStrings(): AppStrings = AppStrings(
    language = AppLanguage.SINHALA,
    appTitle = "රුපියල් සත",
    splashTagline = "පෞද්ගලික මුදල් කළමනාකරු",
    navHome = "මුල් පිටුව",
    navLedger = "ගනුදෙනු",
    navAnalytics = "විශ්ලේෂණ",
    navPlan = "සැලසුම්",
    navGuide = "උපදෙස්",
    daily = "දෛනික",
    monthly = "මාසික",
    yearly = "වාර්ෂික",
    netBalance = "ශුද්ධ ශේෂය",
    income = "ආදායම",
    expenses = "වියදම්",
    expense = "වියදම",
    savingsRate = "ඉතිරිය",
    recentTransactions = "මෑත ගනුදෙනු",
    viewAll = "සියල්ල",
    addTransaction = "නව සටහනක්",
    editTransaction = "සටහන සංස්කරණය",
    dueBillsTitle = "ගෙවිය යුතු බිල්පත්",
    logNow = "සටහන් කරන්න",
    budgetAlertBannerTitle = "අයවැය අවධානය",
    budgetExceededShort = "සීමාව ඉක්මවා ඇත",
    budgetWarningShort = "සීමාවට ආසන්නයි",
    noTransactionsTitle = "මෙම කාලසීමාවේ සටහන් කිසිවක් නැත",
    noTransactionsHint = "රුපියල්, යුරෝ, ඩොලර් හෝ වෙනත් මුදල් ඒකකයකින් වියදමක් හෝ ආදායමක් එක් කිරීමට + බොත්තම ඔබන්න.",
    searchPlaceholder = "නම, කාණ්ඩය හෝ සටහන සොයන්න...",
    allTypes = "සියල්ල",
    allCategories = "සියලු කාණ්ඩ",
    clearFilters = "මකන්න",
    deleteConfirmTitle = "සටහන මකන්නද?",
    deleteConfirmBody = "මෙම සටහන ඔබගේ දුරකථනයෙන් ස්ථිරවම ඉවත් වනු ඇත.",
    delete = "මකන්න",
    cancel = "අවලංගු කරන්න",
    save = "සුරකින්න",
    titleLabel = "විස්තරය / මාතෘකාව",
    titlePlaceholder = "උදා: සිල්ලර බඩු, දිවා ආහාරය, වැටුප",
    amountLabel = "මුදල",
    currencyLabel = "මුදල් ඒකකය",
    categoryLabel = "කාණ්ඩය",
    addCategory = "+ නව කාණ්ඩයක්",
    customCategoryNameHint = "උදා: අන්තර්ජාලය, උපකාරක පන්ති",
    deleteCategory = "කාණ්ඩය මකන්න",
    paymentMethodLabel = "ගෙවීමේ ක්‍රමය",
    dateLabel = "දිනය",
    noteLabel = "අමතර සටහන (විකල්ප)",
    notePlaceholder = "බිල්පත් අංකය හෝ විස්තර...",
    validationAmountError = "0 ට වැඩි මුදලක් ඇතුළත් කරන්න",
    validationTitleError = "කෙටි මාතෘකාවක් ඇතුළත් කරන්න",
    originalAmountPrefix = "මුල් මුදල:",
    spendingBreakdown = "කාණ්ඩ අනුව වියදම්",
    trendOverTime = "මුදල් ප්‍රවාහ ප්‍රවණතාව",
    smartInsights = "වියදම් විශ්ලේෂණ",
    dailyAverageSpend = "දෛනික සාමාන්‍ය වියදම",
    topCategory = "වැඩිම වියදම් කාණ්ඩය",
    transactionCountLabel = "මුළු සටහන්",
    noAnalyticsData = "ප්‍රස්තාර සහ විශ්ලේෂණ බැලීමට මෙම කාලසීමාවට වියදම් හෝ ආදායම් එක් කරන්න.",
    insightTopCategoryTemplate = "{cat} ඔබගේ මුළු වියදම් වලින් {pct}% ක් වේ.",
    insightNetCashflowTemplate = "මෙම කාලසීමාවේ ශුද්ධ ඉතිරිය {amount} ({pct}%).",
    budgetsTitle = "අයවැය",
    saveUpTab = "ඉතිරි කිරීම",
    savingsGoalsTitle = "ඉතිරි කිරීමේ ඉලක්ක (Save Up)",
    addSavingsGoal = "නව ඉතිරි කිරීමේ ඉලක්කයක්",
    editSavingsGoal = "ඉලක්කය සංස්කරණය",
    goalTitleLabel = "ඉලක්කයේ නම",
    goalTitlePlaceholder = "උදා: හදිසි අරමුදල, නව බයිසිකලය",
    targetAmountLabel = "ඉලක්ක මුදල",
    savedSoFarLabel = "මෙතෙක් ඉතිරි කළ",
    contributeAction = "+ මුදල් එක් කරන්න",
    contributeAmountLabel = "එක් කරන මුදල",
    goalReachedBadge = "ඉලක්කය සපුරා ඇත",
    noSavingsGoalsHint = "ඉතිරි කිරීමේ ඉලක්කයක් සාදා දිනපතා මතක් කිරීම් (Notifications) සක්‍රීය කරන්න.",
    reminderToggleLabel = "දෛනික මතක් කිරීම් (Notifications)",
    reminderToggleDesc = "වියදම් සටහන් කිරීමට සහ ඉතිරි කිරීමට සෑම දිනකම රාත්‍රී 8:00 ට මතක් කිරීමක් ලබා ගන්න.",
    reminderTimeLabel = "සෑම දිනකම රාත්‍රී 8:00 ට",
    reminderNotificationTitle = "රුපියල් සත • දෛනික මතක් කිරීම",
    reminderNotificationBody = "අද වියදම් සටහන් කර ඔබගේ ඉතිරි කිරීමේ ඉලක්ක වෙත මුදල් එක් කරන්න!",
    sendTestReminder = "පරීක්ෂා කරන්න",
    permissionNeededMsg = "දැනුම්දීම් (Notifications) සඳහා අවසර ලබා දෙන්න.",
    recurringBillsTitle = "නිත්‍ය බිල්පත්",
    setBudget = "අයවැය සකසන්න",
    overallMonthlyBudget = "මුළු මාසික අයවැය",
    monthlyLimit = "මාසික සීමාව",
    spentLabel = "වියදම් කළ",
    remainingLabel = "ඉතිරි",
    overByLabel = "වැඩිපුර",
    statusSafe = "සාමාන්‍යයි",
    statusNearLimit = "සීමාවට ආසන්නයි (80%+)",
    statusExceeded = "සීමාව ඉක්මවා ඇත",
    addRecurring = "නිත්‍ය සටහනක් එක් කරන්න",
    editRecurring = "නිත්‍ය සටහන සංස්කරණය",
    frequencyLabel = "නැවත සිදුවන කාලය",
    nextDueLabel = "ඊළඟ දිනය",
    activeLabel = "සක්‍රීයයි",
    pausedLabel = "නවතා ඇත",
    dueNowBadge = "ගෙවිය යුතුයි",
    noBudgetsHint = "මුළු මාසික වියදම් සඳහා හෝ ආහාර, ප්‍රවාහන, බිල්පත් සඳහා අයවැය සීමා සකසන්න.",
    noRecurringHint = "විදුලි බිල්, ජල බිල්, නිවාස කුලී හෝ මාසික වැටුප එක් කර එක් ක්ලික් කිරීමකින් සටහන් කරන්න.",
    settingsTitle = "සැකසුම් සහ උපස්ථ",
    languageLabel = "භාෂාව / Language",
    displayCurrencyLabel = "පෙන්වන මුදල් ඒකකය",
    exchangeRateSection = "විදේශ විනිමය අනුපාත",
    syncLiveRates = "සජීවී අනුපාත යාවත්කාලීන කරන්න",
    syncingRates = "යාවත්කාලීන වේ...",
    autoSyncRatesTitle = "අන්තර්ජාලය ඇති විට ස්වයංක්‍රීයව යාවත්කාලීන කරන්න",
    autoSyncRatesDesc = "අන්තර්ජාලය ඇති විට පොදු විනිමය අනුපාත ලබා ගනී; නැති විට සුරැකි අනුපාත භාවිතා කරයි.",
    lastUpdatedLive = "සජීවී අනුපාත යාවත්කාලීන කළේ:",
    usingOfflineRates = "සුරැකි අනුපාත භාවිතා වේ",
    editRateLabel = "අභිරුචි 1 ඒකකය = රුපියල් අනුපාතය",
    rateAttribution = "ExchangeRate-API මගින් සජීවී අනුපාත",
    themeLabel = "පෙනුම",
    themeSystem = "පද්ධතිය",
    themeLight = "ආලෝකමත්",
    themeDark = "අඳුරු",
    backupSectionTitle = "උපස්ථ (Backup) සහ Excel අපනයනය",
    backupSectionDesc = "ඔබගේ දත්ත දුරකථනයේ සුරැකේ. ඕනෑම වේලාවක CSV හෝ JSON ගොනු ලෙස අපනයනය කරන්න.",
    exportCsv = "CSV ගොනුවක් ලෙස සුරකින්න",
    exportJsonBackup = "JSON උපස්ථයක් (Backup) සුරකින්න",
    restoreJsonBackup = "JSON උපස්ථය නැවත පිහිටුවන්න",
    clearAllData = "සියලු දත්ත මකන්න",
    clearAllConfirmBody = "මෙමගින් දුරකථනයේ ඇති සියලු ගනුදෙනු, අයවැය, ඉතිරි කිරීමේ ඉලක්ක සහ නිත්‍ය බිල්පත් මැකී යනු ඇත.",
    guideTitle = "රුපියල් සත භාවිතා කරන ආකාරය",
    guideSubtitle = "ශ්‍රී ලංකාවේ සහ විදේශීය පරිශීලකයින් සඳහා මාර්ගෝපදේශය",
    guideSections = listOf(
        GuideSection(
            title = "1. දෛනික, මාසික සහ වාර්ෂික වියදම් සටහන් කිරීම",
            summary = "ඉහළ තීරුවෙන් කාලසීමාව පහසුවෙන් මාරු කරන්න.",
            steps = listOf(
                "මුල් පිටුව, ගනුදෙනු හෝ විශ්ලේෂණ පිටුවල ඉහළින් ඇති දෛනික, මාසික, හෝ වාර්ෂික බොත්තම් තෝරන්න.",
                "< සහ > ඊතල මගින් පෙර දින, මාස හෝ වසර පරීක්ෂා කරන්න.",
                "වියදමක් හෝ ආදායමක් එක් කිරීමට + බොත්තම ඔබන්න. ඔබට අවශ්‍ය නව කාණ්ඩද එක් කළ හැක."
            )
        ),
        GuideSection(
            title = "2. ශ්‍රී ලංකා රුපියල් සහ විදේශ මුදල් භාවිතය",
            summary = "LKR, EUR, USD, GBP ඇතුළු මුදල් ඒකක 10ක් සහාය දක්වයි.",
            steps = listOf(
                "ඉහළ තීරුවේ ඇති මුදල් ඒකක බොත්තම (උදා: LKR හෝ EUR) ඔබා පෙන්වන මුදල් ඒකකය මාරු කරන්න.",
                "ගනුදෙනුවක් එක් කිරීමේදී විදේශ මුදල් ඒකකයෙන්ම එය සටහන් කළ හැක."
            )
        ),
        GuideSection(
            title = "3. භාෂා 9 කින් භාවිතා කිරීම",
            summary = "ඉංග්‍රීසි, සිංහල, දෙමළ සහ යුරෝපීය/ආසියානු භාෂා.",
            steps = listOf(
                "ඉහළ දකුණු කෙළවරේ ඇති භාෂා බොත්තම ඔබා ක්ෂණිකව භාෂාව මාරු කරන්න."
            )
        ),
        GuideSection(
            title = "4. අයවැය, ඉතිරි කිරීමේ ඉලක්ක සහ දැනුම්දීම්",
            summary = "මාසික බිල්පත් පාලනය කර ඉතිරි කිරීමේ ඉලක්ක සපුරා ගන්න.",
            steps = listOf(
                "සැලසුම් (Plan) ටැබයෙන් අයවැය, ඉතිරි කිරීම (Save Up) සහ නිත්‍ය බිල්පත් කළමනාකරණය කරන්න.",
                "දිනපතා මතක් කිරීම් සඳහා දෛනික දැනුම්දීම් සක්‍රීය කරන්න."
            )
        ),
        GuideSection(
            title = "5. උපස්ථ (Backup) සහ Excel අපනයනය",
            summary = "ඔබගේ දත්ත පහසුවෙන් සුරකින්න.",
            steps = listOf(
                "සැකසුම් (Settings) වෙතින් JSON උපස්ථයක් හෝ Excel සඳහා CSV ගොනුවක් අපනයනය කරන්න."
            )
        )
    ),
    msgSaved = "සුරැකිණි",
    msgDeleted = "සටහන මකා දමන ලදී",
    msgRatesUpdated = "සජීවී විනිමය අනුපාත යාවත්කාලීන විය",
    msgRatesOffline = "අන්තර්ජාලය නැත — සුරැකි අනුපාත භාවිතා වේ",
    msgExportSuccess = "ගොනුව සාර්ථකව සුරැකිණි",
    msgRestoreSuccess = "උපස්ථය ප්‍රතිසාධනය විය",
    msgActionFailed = "ක්‍රියාව සම්පූර්ණ කිරීමට නොහැකි විය",
    msgReminderEnabled = "දෛනික දැනුම්දීම් සක්‍රීය කරන ලදී",
    profilesTitle = "පවුලේ පැතිකඩ (Profiles)",
    allFamilyLabel = "මුළු පවුලම",
    switchProfileTitle = "පවුලේ සාමාජිකයා තෝරන්න",
    addProfileAction = "+ සාමාජිකයෙක් එක් කරන්න",
    editProfileTitle = "සාමාජිකයා සංස්කරණය",
    profileNameLabel = "නම",
    profileNameHint = "උදා: කසුන්, අම්මා, දියණිය",
    profileRoleLabel = "ඥාතිත්වය",
    profileColorLabel = "වර්ණය",
    memberLabel = "පැතිකඩ",
    deleteProfileConfirm = "මෙම සාමාජිකයා ඉවත් කරන්නද? ඔවුන්ගේ සටහන් 'මම' වෙත මාරු වනු ඇත.",
    budgetAlertNotificationTitleTemplate = "අයවැය අවධානය • {profile}",
    budgetAlertWarningBodyTemplate = "{cat} වියදම 80% සීමාව ඉක්මවා ඇත ({pct}% — {spent} / {limit}).",
    budgetAlertExceededBodyTemplate = "{cat} මාසික අයවැය සීමාව ඉක්මවා ඇත ({pct}% — {spent} / {limit})!",
    defaultBudgetThresholdLabel = "පෙරනිමි මාසික අනතුරු ඇඟවීමේ සීමාව (80%)",
    saveCsvToFolder = "CSV දුරකථන ෆෝල්ඩරයට සුරකින්න",
    saveJsonToFolder = "JSON දුරකථන ෆෝල්ඩරයට සුරකින්න",
    chooseOtherFolder = "වෙනත් ෆෝල්ඩරයක් තෝරන්න",
    localOnlyBadge = "100% දුරකථනයේ පමණි • දත්ත පිටතට නොයයි",
    activeProfileExportTemplate = "පැතිකඩ: {profile} • ගනුදෙනු {count}",
    savedToFolderTemplate = "දුරකථනයේ සුරැකිණි: {path}",
    checkBudgetAlertsAction = "80% අයවැය අනතුරු ඇඟවීම පරීක්ෂා කරන්න"
)

fun tamilStrings(): AppStrings = AppStrings(
    language = AppLanguage.TAMIL,
    appTitle = "ரூபாய் சதம்",
    splashTagline = "தனிப்பட்ட பண மேலாளர்",
    navHome = "முகப்பு",
    navLedger = "பட்டியல்",
    navAnalytics = "பகுப்பாய்வு",
    navPlan = "திட்டம்",
    navGuide = "வழிகாட்டி",
    daily = "தினசரி",
    monthly = "மாதாந்திர",
    yearly = "வருடாந்திர",
    netBalance = "நிகர இருப்பு",
    income = "வருமானம்",
    expenses = "செலவுகள்",
    expense = "செலவு",
    savingsRate = "சேமிப்பு",
    recentTransactions = "சமீபத்திய பதிவுகள்",
    viewAll = "அனைத்தும்",
    addTransaction = "புதிய பதிவு",
    editTransaction = "பதிவை திருத்து",
    dueBillsTitle = "செலுத்த வேண்டிய பில்கள்",
    logNow = "பதிவு செய்",
    budgetAlertBannerTitle = "பட்ஜெட் எச்சரிக்கை",
    budgetExceededShort = "வரம்பை மீறியது",
    budgetWarningShort = "வரம்புக்கு அருகில்",
    noTransactionsTitle = "இந்தக் காலத்தில் பதிவுகள் இல்லை",
    noTransactionsHint = "செலவு அல்லது வருமானத்தைச் சேர்க்க கீழே உள்ள பச்சை + பொத்தானை அழுத்தவும்.",
    searchPlaceholder = "தலைப்பு, வகை அல்லது குறிப்பைத் தேடு...",
    allTypes = "அனைத்தும்",
    allCategories = "அனைத்து வகைகள்",
    clearFilters = "அழி",
    deleteConfirmTitle = "பதிவை நீக்கவா?",
    deleteConfirmBody = "இது உங்கள் சாதனத்திலிருந்து நிரந்தரமாக நீக்கப்படும்.",
    delete = "நீக்கு",
    cancel = "ரத்து",
    save = "சேமி",
    titleLabel = "தலைப்பு / விவரம்",
    titlePlaceholder = "எ.கா: மளிகை, மதிய உணவு, சம்பளம்",
    amountLabel = "தொகை",
    currencyLabel = "நாணயம்",
    categoryLabel = "வகை",
    addCategory = "+ புதிய வகை",
    customCategoryNameHint = "எ.கா: இணையம், செல்லப்பிராணி",
    deleteCategory = "வகையை நீக்கு",
    paymentMethodLabel = "பணம் செலுத்தும் முறை",
    dateLabel = "தேதி",
    noteLabel = "குறிப்பு (விருப்பம்)",
    notePlaceholder = "ரசீது எண் அல்லது குறிப்பு...",
    validationAmountError = "0-க்கு மேல் உள்ள தொகையை உள்ளிடவும்",
    validationTitleError = "ஒரு சிறிய தலைப்பை உள்ளிடவும்",
    originalAmountPrefix = "அசல்:",
    spendingBreakdown = "வகை வாரியான செலவு",
    trendOverTime = "பணப்புழக்கப் போக்கு",
    smartInsights = "செலவுத் தகவல்கள்",
    dailyAverageSpend = "தினசரி சராசரி",
    topCategory = "அதிக செலவு வகை",
    transactionCountLabel = "மொத்த பதிவுகள்",
    noAnalyticsData = "விளக்கப்படங்களைப் பார்க்க செலவு அல்லது வருமானத்தைச் சேர்க்கவும்.",
    insightTopCategoryTemplate = "இந்தக் காலத்தில் உங்கள் செலவில் {cat} {pct}% ஆகும்.",
    insightNetCashflowTemplate = "நிகர பணப்புழக்கம் {amount} ({pct}% சேமிப்பு விகிதம்).",
    budgetsTitle = "பட்ஜெட்",
    saveUpTab = "சேமிப்பு",
    savingsGoalsTitle = "சேமிப்பு இலக்குகள் (Save Up)",
    addSavingsGoal = "புதிய சேமிப்பு இலக்கு",
    editSavingsGoal = "இலக்கைத் திருத்து",
    goalTitleLabel = "இலக்கின் பெயர்",
    goalTitlePlaceholder = "எ.கா: அவசர நிதி, பயணம்",
    targetAmountLabel = "இலக்குத் தொகை",
    savedSoFarLabel = "இதுவரை சேமித்தது",
    contributeAction = "+ சேமிப்பைச் சேர்",
    contributeAmountLabel = "சேர்க்கும் தொகை",
    goalReachedBadge = "இலக்கு எட்டப்பட்டது",
    noSavingsGoalsHint = "சேமிப்பு இலக்கை உருவாக்கி தினசரி நினைவூட்டல்களைப் பெறுங்கள்.",
    reminderToggleLabel = "தினசரி நினைவூட்டல்கள்",
    reminderToggleDesc = "தினமும் இரவு 8:00 மணிக்கு செலவுகளைப் பதிவு செய்யவும் சேமிக்கவும் நினைவூட்டல் பெறுங்கள்.",
    reminderTimeLabel = "தினமும் இரவு 8:00 மணி",
    reminderNotificationTitle = "ரூபாய் சதம் • தினசரி நினைவூட்டல்",
    reminderNotificationBody = "இன்றைய செலவுகளைப் பதிவு செய்து உங்கள் சேமிப்பு இலக்கில் சேர்க்கவும்!",
    sendTestReminder = "சோதனை எச்சரிக்கை",
    permissionNeededMsg = "தினசரி நினைவூட்டல்களுக்கு அறிவிப்பு அனுமதியை வழங்கவும்.",
    recurringBillsTitle = "தொடர் பில்கள்",
    setBudget = "பட்ஜெட் அமை",
    overallMonthlyBudget = "மொத்த மாதாந்திர பட்ஜெட்",
    monthlyLimit = "மாத வரம்பு",
    spentLabel = "செலவு",
    remainingLabel = "மீதி",
    overByLabel = "அதிகம்",
    statusSafe = "சீரானது",
    statusNearLimit = "வரம்புக்கு அருகில் (80%+)",
    statusExceeded = "மீறியது",
    addRecurring = "தொடர் பதிவைச் சேர்",
    editRecurring = "தொடர் பதிவைத் திருத்து",
    frequencyLabel = "சுழற்சி",
    nextDueLabel = "அடுத்த தேதி",
    activeLabel = "செயலில்",
    pausedLabel = "இடைநிறுத்தம்",
    dueNowBadge = "செலுத்த வேண்டியது",
    noBudgetsHint = "மொத்த செலவு அல்லது உணவு, போக்குவரத்து, பில்களுக்கு மாத வரம்பை அமைக்கவும்.",
    noRecurringHint = "மின்சாரம், வாடகை, அல்லது மாத சம்பளத்தைச் சேர்த்து ஒரே தட்டலில் பதிவு செய்யுங்கள்.",
    settingsTitle = "அமைப்புகள் & காப்பு",
    languageLabel = "மொழி / Language",
    displayCurrencyLabel = "காட்டும் நாணயம்",
    exchangeRateSection = "நாணய மாற்று விகிதங்கள்",
    syncLiveRates = "நேரடி விகிதங்களைப் புதுப்பி",
    syncingRates = "புதுப்பிக்கிறது...",
    autoSyncRatesTitle = "ஆன்லைனில் தானாகப் புதுப்பி",
    autoSyncRatesDesc = "ஆன்லைனில் இருக்கும்போது பொது விகிதங்களைப் பெறும்; ஆஃப்லைனில் சேமித்த விகிதங்களைப் பயன்படுத்தும்.",
    lastUpdatedLive = "நேரடி விகிதம் புதுப்பிக்கப்பட்டது:",
    usingOfflineRates = "சேமித்த ஆஃப்லைன் விகிதங்கள் பயன்பாட்டில் உள்ளன",
    editRateLabel = "தனிப்பயன் 1 அலகு = LKR விகிதம்",
    rateAttribution = "ExchangeRate-API வழியாக நேரடி விகிதங்கள்",
    themeLabel = "தோற்றம்",
    themeSystem = "கணினி",
    themeLight = "வெளிச்சம்",
    themeDark = "இருள்",
    backupSectionTitle = "காப்பு & Excel ஏற்றுமதி",
    backupSectionDesc = "உங்கள் பதிவுகள் உங்கள் தொலைபேசியில் பாதுகாப்பாக இருக்கும். எப்போது வேண்டுமானாலும் CSV அல்லது JSON ஆக ஏற்றுமதி செய்யலாம்.",
    exportCsv = "CSV கோப்பாக ஏற்றுமதி",
    exportJsonBackup = "JSON காப்பு ஏற்றுமதி",
    restoreJsonBackup = "JSON காப்பை மீட்டமை",
    clearAllData = "அனைத்து தரவையும் அழி",
    clearAllConfirmBody = "இது சாதனத்தில் உள்ள அனைத்து பதிவுகள், பட்ஜெட்டுகள் மற்றும் சேமிப்பு இலக்குகளையும் அழிக்கும்.",
    guideTitle = "ரூபாய் சதம் பயன்பாட்டு வழிகாட்டி",
    guideSubtitle = "இலங்கை மற்றும் உலகளாவிய பயனர்களுக்கான வழிகாட்டி",
    guideSections = listOf(
        GuideSection(
            title = "1. தினசரி, மாதாந்திர & வருடாந்திர கண்காணிப்பு",
            summary = "மேல் பட்டியிலிருந்து கால அளவை எளிதாக மாற்றவும்.",
            steps = listOf(
                "தினசரி, மாதாந்திர அல்லது வருடாந்திர பொத்தான்களைத் தட்டவும்.",
                "+ பொத்தானை அழுத்தி செலவு அல்லது வருமானத்தைச் சேர்க்கவும்; புதிய வகைகளையும் உருவாக்கலாம்."
            )
        ),
        GuideSection(
            title = "2. பல நாணய ஆதரவு (LKR, EUR, USD...)",
            summary = "10 நாணயங்களில் செலவுகளைப் பதிவு செய்யலாம்.",
            steps = listOf(
                "மேல் பட்டியில் உள்ள நாணயத்தைத் தட்டி காட்சி நாணயத்தை மாற்றவும்."
            )
        ),
        GuideSection(
            title = "3. பட்ஜெட், சேமிப்பு & நினைவூட்டல்கள்",
            summary = "செலவுகளைக் கட்டுப்படுத்தி சேமிப்பை வளர்க்கவும்.",
            steps = listOf(
                "திட்டம் (Plan) தாவலில் பட்ஜெட்டுகள், சேமிப்பு இலக்குகள் (Save Up) மற்றும் தொடர் பில்களை நிர்வகிக்கவும்."
            )
        ),
        GuideSection(
            title = "4. காப்பு மற்றும் ஏற்றுமதி",
            summary = "எப்போது வேண்டுமானாலும் CSV அல்லது JSON காப்பு எடுக்கலாம்.",
            steps = listOf(
                "அமைப்புகள் (Settings) பக்கத்தில் CSV அல்லது JSON கோப்பாக சேமிக்கவும்."
            )
        )
    ),
    msgSaved = "சேமிக்கப்பட்டது",
    msgDeleted = "நீக்கப்பட்டது",
    msgRatesUpdated = "நாணய விகிதங்கள் புதுப்பிக்கப்பட்டன",
    msgRatesOffline = "ஆஃப்லைன் — சேமித்த விகிதங்கள்",
    msgExportSuccess = "ஏற்றுமதி வெற்றி",
    msgRestoreSuccess = "காப்பு மீட்டமைக்கப்பட்டது",
    msgActionFailed = "செயலை முடிக்க முடியவில்லை",
    msgReminderEnabled = "தினசரி நினைவூட்டல்கள் இயக்கப்பட்டன",
    profilesTitle = "குடும்ப சுயவிவரங்கள்",
    allFamilyLabel = "அனைவரும்",
    switchProfileTitle = "குடும்ப உறுப்பினரைத் தேர்ந்தெடுக்கவும்",
    addProfileAction = "+ உறுப்பினர் சேர்க்க",
    editProfileTitle = "உறுப்பினரைத் திருத்து",
    profileNameLabel = "பெயர்",
    profileNameHint = "எ.கா: கவின், மாயா",
    profileRoleLabel = "உறவுமுறை",
    profileColorLabel = "நிறம்",
    memberLabel = "சுயவிவரம்",
    deleteProfileConfirm = "இந்த சுயவிவரத்தை நீக்கவா? இவரின் பதிவுகள் 'நான்' என்பதற்கு மாற்றப்படும்.",
    budgetAlertNotificationTitleTemplate = "பட்ஜெட் எச்சரிக்கை • {profile}",
    budgetAlertWarningBodyTemplate = "{cat} செலவு 80% ஐத் தாண்டியது ({pct}% — {spent} / {limit}).",
    budgetAlertExceededBodyTemplate = "{cat} மாதாந்திர பட்ஜெட் வரம்பை மீறியது ({pct}% — {spent} / {limit})!",
    defaultBudgetThresholdLabel = "இயல்புநிலை மாதாந்திர எச்சரிக்கை வரம்பு (80%)",
    saveCsvToFolder = "சுயவிவர CSV-ஐ சாதன கோப்புறையில் சேமி",
    saveJsonToFolder = "சுயவிவர JSON-ஐ சாதன கோப்புறையில் சேமி",
    chooseOtherFolder = "வேறு கோப்புறையைத் தேர்ந்தெடு",
    localOnlyBadge = "100% சாதனத்தில் மட்டும் • தரவு வெளியேறாது",
    activeProfileExportTemplate = "சுயவிவரம்: {profile} • {count} பதிவுகள்",
    savedToFolderTemplate = "உள்ளூரில் சேமிக்கப்பட்டது: {path}",
    checkBudgetAlertsAction = "80% பட்ஜெட் எச்சரிக்கையை சரிபார்"
)
