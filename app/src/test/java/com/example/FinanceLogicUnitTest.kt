package com.example

import com.example.data.local.BackupSerializer
import com.example.data.local.BudgetEntity
import com.example.data.local.CustomCategoryEntity
import com.example.data.local.LocalExportStorage
import com.example.data.local.RecurringRuleEntity
import com.example.data.local.RupiyalSathaBackup
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.AppLanguage
import com.example.data.model.CategoryCatalog
import com.example.data.model.FamilyRole
import com.example.data.model.ProfileIds
import com.example.data.model.SupportedCurrencies
import com.example.data.model.TransactionType
import com.example.data.remote.DailyExchangeRateScheduler
import com.example.data.remote.ExchangeRateMapper
import com.example.notifications.BudgetThresholdEvaluator
import com.example.notifications.ThresholdTier
import com.example.ui.i18n.stringsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class FinanceLogicUnitTest {

    @Test
    fun currencyConversionRoundTrip_isAccurate() {
        val rates = mapOf("LKR" to 1.0, "EUR" to 320.0, "USD" to 300.0)
        val inLkr = SupportedCurrencies.convertToLkr(10.0, "EUR", rates)
        assertEquals(3200.0, inLkr, 0.001)

        val formattedLkr = SupportedCurrencies.formatAmount(inLkr, "LKR", rates, AppLanguage.ENGLISH)
        assertEquals("Rs. 3,200.00", formattedLkr)

        val formattedSi = SupportedCurrencies.formatAmount(inLkr, "LKR", rates, AppLanguage.SINHALA)
        assertEquals("රු. 3,200.00", formattedSi)

        val formattedEur = SupportedCurrencies.formatAmount(inLkr, "EUR", rates, AppLanguage.ENGLISH)
        assertEquals("€10.00", formattedEur)
    }

    @Test
    fun backupJsonAndCsvSerialization_preservesAllEntitiesAndProfiles() {
        val me = UserProfileEntity(
            id = ProfileIds.DEFAULT_ME,
            name = "Me",
            roleKey = FamilyRole.ME.key,
            colorHex = 0xFF102A43L
        )
        val wife = UserProfileEntity(
            id = "wife_1",
            name = "Amaya",
            roleKey = FamilyRole.WIFE.key,
            colorHex = 0xFF0E9F6EL
        )
        val tx = TransactionEntity(
            id = 1L,
            title = "Colombo Lunch",
            amountOriginal = 1500.0,
            currencyCode = "LKR",
            amountInLkr = 1500.0,
            type = "EXPENSE",
            categoryId = "food",
            paymentMethod = "cash",
            note = "Rice & Curry",
            profileId = "wife_1"
        )
        val budget = BudgetEntity(
            categoryId = "utilities",
            limitAmountOriginal = 25000.0,
            currencyCode = "LKR",
            limitInLkr = 25000.0,
            profileId = "wife_1"
        )
        val rule = RecurringRuleEntity(
            id = 2L,
            title = "CEB Bill",
            amountOriginal = 4500.0,
            currencyCode = "LKR",
            amountInLkr = 4500.0,
            type = "EXPENSE",
            categoryId = "utilities",
            paymentMethod = "lanka_qr",
            frequency = "MONTHLY",
            nextDueMillis = 1700000000000L,
            profileId = ProfileIds.DEFAULT_ME
        )
        val customCat = CustomCategoryEntity(
            id = "custom_fiber",
            name = "Fiber Internet",
            type = "EXPENSE",
            colorHex = 0xFF0E9F6E
        )
        val goal = SavingsGoalEntity(
            id = 5L,
            title = "Emergency Fund",
            targetAmountOriginal = 100000.0,
            savedAmountOriginal = 25000.0,
            currencyCode = "LKR",
            targetInLkr = 100000.0,
            savedInLkr = 25000.0,
            reminderEnabled = true,
            note = "Monthly reserve",
            profileId = "wife_1"
        )
        val backup = RupiyalSathaBackup(
            userProfiles = listOf(me, wife),
            transactions = listOf(tx),
            budgets = listOf(budget),
            recurringRules = listOf(rule),
            customCategories = listOf(customCat),
            savingsGoals = listOf(goal)
        )

        val json = BackupSerializer.toJson(backup)
        val decoded = BackupSerializer.fromJson(json)
        assertNotNull(decoded)
        assertEquals(3, decoded!!.schemaVersion)
        assertEquals(2, decoded.userProfiles.size)
        assertEquals("Amaya", decoded.userProfiles[1].name)
        assertEquals(FamilyRole.WIFE, decoded.userProfiles[1].familyRole)
        assertEquals(1, decoded.transactions.size)
        assertEquals("Colombo Lunch", decoded.transactions.first().title)
        assertEquals("wife_1", decoded.transactions.first().profileId)
        assertEquals(1, decoded.budgets.size)
        assertEquals("wife_1", decoded.budgets.first().profileId)
        assertEquals(1, decoded.recurringRules.size)
        assertEquals(1, decoded.customCategories.size)
        assertEquals("Fiber Internet", decoded.customCategories.first().name)
        assertEquals(1, decoded.savingsGoals.size)
        assertEquals("Emergency Fund", decoded.savingsGoals.first().title)
        assertEquals("wife_1", decoded.savingsGoals.first().profileId)
        assertEquals(25000.0, decoded.savingsGoals.first().savedInLkr, 0.001)

        val csv = BackupSerializer.toCsv(listOf(tx), mapOf(me.id to me, wife.id to wife))
        assertTrue(csv.contains("ID,Date,Profile,Title"))
        assertTrue(csv.contains("Amaya"))
        assertTrue(csv.contains("Colombo Lunch"))
        assertTrue(csv.contains("1500.00"))
    }

    @Test
    fun backupLegacyV2Json_deserializesWithDefaultProfileFallback() {
        val legacyJson = """
            {
              "schemaVersion": 2,
              "appName": "Rupiyal Satha",
              "exportedAtMillis": 1700000000000,
              "transactions": [
                {
                  "id": 10,
                  "title": "Legacy Coffee",
                  "amountOriginal": 650.0,
                  "currencyCode": "LKR",
                  "amountInLkr": 650.0,
                  "type": "EXPENSE",
                  "categoryId": "food",
                  "paymentMethod": "cash"
                }
              ]
            }
        """.trimIndent()

        val decoded = BackupSerializer.fromJson(legacyJson)
        assertNotNull(decoded)
        assertEquals(2, decoded!!.schemaVersion)
        assertTrue(decoded.userProfiles.isEmpty())
        assertEquals(1, decoded.transactions.size)
        assertEquals(ProfileIds.DEFAULT_ME, decoded.transactions.first().profileId)
    }

    @Test
    fun familyRoleResolutionAnd9LanguageProfileLabels_workCorrectly() {
        assertEquals(FamilyRole.ME, FamilyRole.fromKey("me"))
        assertEquals(FamilyRole.HUSBAND, FamilyRole.fromKey("HUSBAND"))
        assertEquals(FamilyRole.WIFE, FamilyRole.fromKey("Wife"))
        assertEquals(FamilyRole.CHILD, FamilyRole.fromKey("child"))
        assertEquals(FamilyRole.COUSIN, FamilyRole.fromKey("COUSIN"))
        assertEquals(FamilyRole.CUSTOM, FamilyRole.fromKey("unknown_role"))

        val en = stringsFor(AppLanguage.ENGLISH)
        AppLanguage.entries.forEach { lang ->
            val s = stringsFor(lang)
            assertTrue(s.allFamilyLabel.isNotBlank())
            assertTrue(s.profilesTitle.isNotBlank())
            assertTrue(s.addProfileAction.isNotBlank())
            FamilyRole.entries.forEach { role ->
                assertTrue(s.roleLabel(role).isNotBlank())
            }
            if (lang != AppLanguage.ENGLISH) {
                assertNotEquals(en.allFamilyLabel, s.allFamilyLabel)
                assertNotEquals(en.roleLabel(FamilyRole.WIFE), s.roleLabel(FamilyRole.WIFE))
            }
        }
    }

    @Test
    fun customCategoryAndUtilityCatalogResolution_works() {
        val custom = CustomCategoryEntity(
            id = "custom_internet",
            name = "Home Fiber",
            type = "EXPENSE",
            colorHex = 0xFF0E9F6E
        )
        val list = CategoryCatalog.forType(TransactionType.EXPENSE, listOf(custom))
        assertTrue(list.any { it.id == "utilities" && it.englishName == "Utility & Bills" })
        assertTrue(list.any { it.id == "custom_internet" && it.englishName == "Home Fiber" })
        assertEquals(
            "Home Fiber",
            CategoryCatalog.byId("custom_internet", TransactionType.EXPENSE, listOf(custom))
                .displayName(AppLanguage.ENGLISH)
        )
    }

    @Test
    fun italianArabicJapaneseTranslations_areFullyLocalized() {
        val en = stringsFor(AppLanguage.ENGLISH)
        listOf(AppLanguage.ITALIAN, AppLanguage.ARABIC, AppLanguage.JAPANESE).forEach { lang ->
            val s = stringsFor(lang)
            assertNotEquals(en.saveUpTab, s.saveUpTab)
            assertNotEquals(en.backupSectionDesc, s.backupSectionDesc)
            assertNotEquals(en.reminderToggleLabel, s.reminderToggleLabel)
            assertTrue(s.guideSections.size >= 4)
            assertNotEquals(
                SupportedCurrencies.LKR.displayName(AppLanguage.ENGLISH),
                SupportedCurrencies.LKR.displayName(lang)
            )
            assertTrue(s.insightTopCategory("Food", 40).contains("40"))
        }
    }

    @Test
    fun budgetThresholdEvaluator_detectsStrictlyOver80PercentAndIsolatesProfiles() {
        val expenses = listOf(
            TransactionEntity(
                id = 1L,
                title = "Groceries",
                amountOriginal = 80_000.0,
                currencyCode = "LKR",
                amountInLkr = 80_000.0,
                type = "EXPENSE",
                categoryId = "food",
                paymentMethod = "cash",
                profileId = ProfileIds.DEFAULT_ME
            ),
            TransactionEntity(
                id = 2L,
                title = "Other Member Expense",
                amountOriginal = 50_000.0,
                currencyCode = "LKR",
                amountInLkr = 50_000.0,
                type = "EXPENSE",
                categoryId = "utilities",
                paymentMethod = "card",
                profileId = "wife_1"
            )
        )

        // Exactly 80.0% of predefined 100,000 LKR should remain SAFE (must exceed 80%)
        val atExact80 = BudgetThresholdEvaluator.evaluateMonthlyBudgetThreshold(
            profileId = ProfileIds.DEFAULT_ME,
            monthExpenses = expenses,
            profileBudgets = emptyList(),
            predefinedOverallLimitLkr = 100_000.0
        )
        assertEquals(1, atExact80.size)
        assertEquals(ThresholdTier.SAFE, atExact80.first().tier)
        assertEquals(80_000.0, atExact80.first().spentInLkr, 0.001)

        // Adding 100 LKR crosses > 80% -> WARNING_80
        val over80Expenses = expenses + TransactionEntity(
            id = 3L,
            title = "Coffee",
            amountOriginal = 100.0,
            currencyCode = "LKR",
            amountInLkr = 100.0,
            type = "EXPENSE",
            categoryId = "food",
            paymentMethod = "cash",
            profileId = ProfileIds.DEFAULT_ME
        )
        val foodBudget = BudgetEntity(
            categoryId = "food",
            limitAmountOriginal = 80_000.0,
            currencyCode = "LKR",
            limitInLkr = 80_000.0,
            profileId = ProfileIds.DEFAULT_ME
        )
        val over80Alerts = BudgetThresholdEvaluator.evaluateMonthlyBudgetThreshold(
            profileId = ProfileIds.DEFAULT_ME,
            monthExpenses = over80Expenses,
            profileBudgets = listOf(foodBudget),
            predefinedOverallLimitLkr = 100_000.0
        )
        val overallAlert = over80Alerts.first { it.categoryId == "ALL" }
        val foodAlert = over80Alerts.first { it.categoryId == "food" }
        assertEquals(ThresholdTier.WARNING_80, overallAlert.tier)
        assertEquals(ThresholdTier.EXCEEDED_100, foodAlert.tier)

        // Combined ALL profile sees both Me + Wife expenses (130,100 > 100,000)
        val combinedAlerts = BudgetThresholdEvaluator.evaluateMonthlyBudgetThreshold(
            profileId = ProfileIds.ALL,
            monthExpenses = over80Expenses,
            profileBudgets = emptyList(),
            predefinedOverallLimitLkr = 100_000.0
        )
        assertEquals(130_100.0, combinedAlerts.first().spentInLkr, 0.001)
        assertEquals(ThresholdTier.EXCEEDED_100, combinedAlerts.first().tier)
    }

    @Test
    fun localExportStorage_writesProfileCsvAndJsonStrictlyToLocalFolder() {
        val tempDir: File = Files.createTempDirectory("rupiyal_export_test").toFile()
        try {
            val wife = UserProfileEntity(
                id = "wife_1",
                name = "Amaya",
                roleKey = FamilyRole.WIFE.key
            )
            val wifeTx = TransactionEntity(
                id = 11L,
                title = "Salon & Spa",
                amountOriginal = 4200.0,
                currencyCode = "LKR",
                amountInLkr = 4200.0,
                type = "EXPENSE",
                categoryId = "personal",
                paymentMethod = "lanka_qr",
                profileId = "wife_1"
            )

            val csvContent = BackupSerializer.toCsv(listOf(wifeTx), mapOf(wife.id to wife))
            val csvName = LocalExportStorage.buildExportFileName(wife.name, "csv", timestampMillis = 1700000000000L)
            assertTrue(csvName.startsWith("rupiyal_satha_amaya_"))
            assertTrue(csvName.endsWith(".csv"))

            val csvSaved = LocalExportStorage.writeToDirectory(tempDir, csvName, csvContent, recordCount = 1)
            val csvFile = File(csvSaved.folderDisplayPath)
            assertTrue(csvFile.exists())
            val readCsv = csvFile.readText(Charsets.UTF_8)
            assertTrue(readCsv.contains("Salon & Spa"))
            assertFalse(readCsv.contains("Legacy Coffee"))

            val jsonContent = BackupSerializer.toJson(
                RupiyalSathaBackup(userProfiles = listOf(wife), transactions = listOf(wifeTx))
            )
            val jsonName = LocalExportStorage.buildExportFileName(wife.name, "json", timestampMillis = 1700000000000L)
            val jsonSaved = LocalExportStorage.writeToDirectory(tempDir, jsonName, jsonContent, recordCount = 1)
            val jsonFile = File(jsonSaved.folderDisplayPath)
            assertTrue(jsonFile.exists())
            val decoded = BackupSerializer.fromJson(jsonFile.readText(Charsets.UTF_8))
            assertNotNull(decoded)
            assertEquals(1, decoded!!.transactions.size)
            assertEquals("wife_1", decoded.transactions.first().profileId)
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun allLanguages_includeLocalizedBudgetAlertsAndLocalExportLabels() {
        val en = stringsFor(AppLanguage.ENGLISH)
        AppLanguage.entries.forEach { lang ->
            val s = stringsFor(lang)
            assertTrue(s.budgetAlertNotificationTitleTemplate.contains("{profile}"))
            assertTrue(s.budgetAlertWarningBodyTemplate.contains("{cat}"))
            assertTrue(s.budgetAlertExceededBodyTemplate.contains("{limit}"))
            assertTrue(s.saveCsvToFolder.isNotBlank())
            assertTrue(s.saveJsonToFolder.isNotBlank())
            assertTrue(s.localOnlyBadge.isNotBlank())
            if (lang != AppLanguage.ENGLISH) {
                assertNotEquals(en.saveCsvToFolder, s.saveCsvToFolder)
                assertNotEquals(en.localOnlyBadge, s.localOnlyBadge)
            }
        }
    }

    @Test
    fun exchangeRateMapperAndCrossCurrencyConversion_workAccurately() {
        val rawApiRates = mapOf(
            "LKR" to 1.0,
            "USD" to 0.0033333333333333335, // 1 USD = 300 LKR
            "EUR" to 0.003125,              // 1 EUR = 320 LKR
            "GBP" to 0.0,                   // invalid zero rate ignored
            "AUD" to -0.005                 // negative rate ignored
        )
        val parsed = ExchangeRateMapper.parseLkrPerUnitRates(rawApiRates)
        assertEquals(1.0, parsed["LKR"]!!, 0.0001)
        assertEquals(300.0, parsed["USD"]!!, 0.01)
        assertEquals(320.0, parsed["EUR"]!!, 0.01)
        assertFalse(parsed.containsKey("GBP"))
        assertFalse(parsed.containsKey("AUD"))

        // Cross-currency conversion: 16 USD (at 300 LKR) = 4,800 LKR = 15 EUR (at 320 LKR)
        val usdToEur = SupportedCurrencies.convertBetween(16.0, "USD", "EUR", parsed)
        assertEquals(15.0, usdToEur, 0.001)

        val lkrToUsd = SupportedCurrencies.convertBetween(6000.0, "LKR", "USD", parsed)
        assertEquals(20.0, lkrToUsd, 0.001)

        val unitRateUsdToEur = SupportedCurrencies.exchangeRateBetween("USD", "EUR", parsed)
        assertEquals(300.0 / 320.0, unitRateUsdToEur, 0.0001)

        val now = 1_750_000_000_000L
        assertTrue(DailyExchangeRateScheduler.isDailyRefreshDue(0L, now))
        assertFalse(DailyExchangeRateScheduler.isDailyRefreshDue(now - 60_000L, now))
        assertTrue(
            DailyExchangeRateScheduler.isDailyRefreshDue(
                now - DailyExchangeRateScheduler.DAILY_INTERVAL_MILLIS,
                now
            )
        )
    }
}
