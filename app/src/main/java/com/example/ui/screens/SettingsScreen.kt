package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.ProfileIds
import com.example.data.model.SupportedCurrencies
import com.example.data.model.ThemePreference
import com.example.ui.FinanceUiState
import com.example.ui.components.localizedDisplayName
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalFinanceColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: FinanceUiState,
    onBack: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onOpenProfilePicker: () -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    onOpenCurrencyPicker: () -> Unit,
    onOpenGuide: () -> Unit,
    onToggleAutoSync: (Boolean) -> Unit,
    onSyncRatesNow: () -> Unit,
    onSaveCustomRate: (currencyCode: String, lkrPerUnit: Double) -> Unit,
    onToggleDailyReminder: (enabled: Boolean, hour: Int, minute: Int, title: String, body: String) -> Unit,
    onSendTestReminder: (title: String, body: String) -> Unit,
    onPermissionNeeded: (String) -> Unit,
    onExportCsvToFolder: () -> Unit,
    onExportJsonToFolder: () -> Unit,
    onPickCsvFolder: () -> Unit,
    onPickJsonFolder: () -> Unit,
    onRestoreJson: () -> Unit,
    onClearAllData: () -> Unit
) {
    BackHandler(onBack = onBack)

    val strings = LocalAppStrings.current
    val financeColors = LocalFinanceColors.current
    val prefs = uiState.preferences

    var showClearConfirm by remember { mutableStateOf(false) }
    var showCustomRateDialog by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(strings.settingsTitle, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.cancel)
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Language, Theme & Guide Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, financeColors.cardBorder.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(strings.languageLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        OutlinedButton(
                            onClick = onOpenLanguagePicker,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_language_picker_button")
                        ) {
                            Icon(Icons.Rounded.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("${prefs.language.nativeName} (${prefs.language.code})")
                        }

                        Text(strings.themeLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemePreference.entries.forEach { themePref ->
                                FilterChip(
                                    selected = prefs.themePreference == themePref,
                                    onClick = { onSelectTheme(themePref) },
                                    label = { Text(strings.themeOptionLabel(themePref)) }
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onOpenProfilePicker,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_profiles_button")
                        ) {
                            Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("${strings.profilesTitle} (${uiState.userProfiles.size})")
                        }

                        OutlinedButton(
                            onClick = onOpenGuide,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.guideTitle)
                        }
                    }
                }
            }

            // Daily Reminders Card
            item {
                DailyReminderCard(
                    reminderEnabled = prefs.reminderEnabled,
                    reminderHour = prefs.reminderHour,
                    reminderMinute = prefs.reminderMinute,
                    onToggleReminder = onToggleDailyReminder,
                    onSendTestReminder = onSendTestReminder,
                    onPermissionNeeded = onPermissionNeeded
                )
            }

            // Currency & Live Rates Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, financeColors.cardBorder.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(strings.exchangeRateSection, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                        OutlinedButton(
                            onClick = onOpenCurrencyPicker,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.CurrencyExchange, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            val currSpec = SupportedCurrencies.byCode(prefs.displayCurrency)
                            Text("${strings.displayCurrencyLabel}: ${currSpec.code} (${currSpec.symbol.trim()})")
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.autoSyncRatesTitle, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    strings.autoSyncRatesDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = prefs.autoFetchRates,
                                onCheckedChange = onToggleAutoSync
                            )
                        }

                        val syncStatus = if (prefs.lastSyncWasLive && prefs.lastRateSyncMillis > 0L) {
                            val dt = SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(prefs.lastRateSyncMillis))
                            "${strings.lastUpdatedLive} $dt"
                        } else {
                            strings.usingOfflineRates
                        }
                        Text(
                            text = syncStatus,
                            style = MaterialTheme.typography.labelMedium,
                            color = financeColors.accentText
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onSyncRatesNow,
                                enabled = !uiState.isSyncingRates,
                                modifier = Modifier.weight(1f)
                            ) {
                                if (uiState.isSyncingRates) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.syncingRates)
                                } else {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.syncLiveRates)
                                }
                            }

                            if (prefs.displayCurrency != "LKR") {
                                OutlinedButton(onClick = { showCustomRateDialog = true }) {
                                    Text("1 ${prefs.displayCurrency} = LKR")
                                }
                            }
                        }

                        Text(
                            text = strings.rateAttribution,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Local Backup & Export Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, financeColors.accent.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Backup, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(strings.backupSectionTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }

                        Text(
                            text = strings.backupSectionDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        val exportProfileName = if (uiState.activeProfileId == ProfileIds.ALL) {
                            strings.allFamilyLabel
                        } else {
                            uiState.activeProfile?.localizedDisplayName(strings) ?: strings.allFamilyLabel
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = financeColors.accent.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = financeColors.accentText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = strings.localOnlyBadge,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = financeColors.accentText
                                    )
                                }
                                Text(
                                    text = strings.activeProfileExportTemplate
                                        .replace("{profile}", exportProfileName)
                                        .replace("{count}", uiState.allTransactions.size.toString()),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Button(
                            onClick = onExportCsvToFolder,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("export_csv_button")
                        ) {
                            Icon(Icons.Rounded.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.saveCsvToFolder)
                        }

                        OutlinedButton(
                            onClick = onExportJsonToFolder,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("export_json_button")
                        ) {
                            Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.saveJsonToFolder)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextButton(
                                onClick = onPickCsvFolder,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_saf_csv_button")
                            ) {
                                Text("${strings.chooseOtherFolder} (CSV)")
                            }
                            TextButton(
                                onClick = onPickJsonFolder,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_saf_json_button")
                            ) {
                                Text("${strings.chooseOtherFolder} (JSON)")
                            }
                        }

                        uiState.lastLocalExportPath?.let { savedPath ->
                            Text(
                                text = strings.savedToFolderTemplate.replace("{path}", savedPath),
                                style = MaterialTheme.typography.labelMedium,
                                color = financeColors.income,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.testTag("local_export_path_text")
                            )
                        }

                        OutlinedButton(
                            onClick = onRestoreJson,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("restore_json_button")
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.restoreJsonBackup)
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        OutlinedButton(
                            onClick = { showClearConfirm = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.clearAllData)
                        }
                    }
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text(strings.clearAllData) },
            text = { Text(strings.clearAllConfirmBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAllData()
                        showClearConfirm = false
                    }
                ) {
                    Text(strings.delete, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showCustomRateDialog && prefs.displayCurrency != "LKR") {
        val currentRate = uiState.ratesLkrPerUnit[prefs.displayCurrency]
            ?: SupportedCurrencies.byCode(prefs.displayCurrency).defaultLkrPerUnit
        var rateInput by remember { mutableStateOf(String.format(Locale.US, "%.2f", currentRate)) }

        AlertDialog(
            onDismissRequest = { showCustomRateDialog = false },
            title = { Text(strings.editRateLabel) },
            text = {
                OutlinedTextField(
                    value = rateInput,
                    onValueChange = { rateInput = it },
                    label = { Text("1 ${prefs.displayCurrency} = LKR") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = rateInput.toDoubleOrNull()
                        if (parsed != null && parsed > 0.0) {
                            onSaveCustomRate(prefs.displayCurrency, parsed)
                            showCustomRateDialog = false
                        }
                    }
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomRateDialog = false }) { Text(strings.cancel) }
            }
        )
    }
}
