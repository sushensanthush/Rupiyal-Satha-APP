package com.example.data.local

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@JsonClass(generateAdapter = true)
data class RupiyalSathaBackup(
    val schemaVersion: Int = 3,
    val appName: String = "Rupiyal Satha",
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val userProfiles: List<UserProfileEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val budgets: List<BudgetEntity> = emptyList(),
    val recurringRules: List<RecurringRuleEntity> = emptyList(),
    val customCategories: List<CustomCategoryEntity> = emptyList(),
    val savingsGoals: List<SavingsGoalEntity> = emptyList()
)

object BackupSerializer {
    private val moshi = Moshi.Builder().build()
    private val adapter = moshi.adapter(RupiyalSathaBackup::class.java).indent("  ")

    fun toJson(backup: RupiyalSathaBackup): String = adapter.toJson(backup)

    fun fromJson(json: String): RupiyalSathaBackup? = runCatching {
        adapter.fromJson(json)
    }.getOrNull()

    fun toCsv(
        transactions: List<TransactionEntity>,
        profilesById: Map<String, UserProfileEntity> = emptyMap()
    ): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val sb = StringBuilder()
        sb.appendLine("ID,Date,Profile,Title,Type,Category,PaymentMethod,OriginalAmount,Currency,AmountLKR,Note")
        transactions.forEach { tx ->
            val dateStr = dateFormat.format(Date(tx.timestampMillis))
            val profileName = profilesById[tx.profileId]?.name ?: tx.profileId
            sb.appendLine(
                listOf(
                    tx.id.toString(),
                    escapeCsv(dateStr),
                    escapeCsv(profileName),
                    escapeCsv(tx.title),
                    escapeCsv(tx.type),
                    escapeCsv(tx.categoryId),
                    escapeCsv(tx.paymentMethod),
                    String.format(Locale.US, "%.2f", tx.amountOriginal),
                    escapeCsv(tx.currencyCode),
                    String.format(Locale.US, "%.2f", tx.amountInLkr),
                    escapeCsv(tx.note)
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    private fun escapeCsv(value: String): String {
        val cleaned = value.replace("\r", " ").replace("\n", " ")
        return if (cleaned.contains(",") || cleaned.contains("\"")) {
            "\"${cleaned.replace("\"", "\"\"")}\""
        } else {
            cleaned
        }
    }
}
