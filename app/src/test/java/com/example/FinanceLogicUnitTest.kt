package com.example

import com.example.data.local.BackupSerializer
import com.example.data.local.BudgetEntity
import com.example.data.local.CustomCategoryEntity
import com.example.data.local.RecurringRuleEntity
import com.example.data.local.RupiyalSathaBackup
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.AppLanguage
import com.example.data.model.CategoryCatalog
import com.example.data.model.SupportedCurrencies
import com.example.data.model.TransactionType
import com.example.ui.i18n.stringsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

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
    fun backupJsonAndCsvSerialization_preservesAllEntities() {
        val tx = TransactionEntity(
            id = 1L,
            title = "Colombo Lunch",
            amountOriginal = 1500.0,
            currencyCode = "LKR",
            amountInLkr = 1500.0,
            type = "EXPENSE",
            categoryId = "food",
            paymentMethod = "cash",
            note = "Rice & Curry"
        )
        val budget = BudgetEntity(
            categoryId = "utilities",
            limitAmountOriginal = 25000.0,
            currencyCode = "LKR",
            limitInLkr = 25000.0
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
            nextDueMillis = 1700000000000L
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
            note = "Monthly reserve"
        )
        val backup = RupiyalSathaBackup(
            transactions = listOf(tx),
            budgets = listOf(budget),
            recurringRules = listOf(rule),
            customCategories = listOf(customCat),
            savingsGoals = listOf(goal)
        )

        val json = BackupSerializer.toJson(backup)
        val decoded = BackupSerializer.fromJson(json)
        assertNotNull(decoded)
        assertEquals(1, decoded!!.transactions.size)
        assertEquals("Colombo Lunch", decoded.transactions.first().title)
        assertEquals(1, decoded.budgets.size)
        assertEquals(1, decoded.recurringRules.size)
        assertEquals(1, decoded.customCategories.size)
        assertEquals("Fiber Internet", decoded.customCategories.first().name)
        assertEquals(1, decoded.savingsGoals.size)
        assertEquals("Emergency Fund", decoded.savingsGoals.first().title)
        assertEquals(25000.0, decoded.savingsGoals.first().savedInLkr, 0.001)

        val csv = BackupSerializer.toCsv(listOf(tx))
        assertTrue(csv.contains("Colombo Lunch"))
        assertTrue(csv.contains("1500.00"))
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
}
