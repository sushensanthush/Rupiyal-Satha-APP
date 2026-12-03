package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.RecurringFrequency
import com.example.data.model.TransactionType
import com.squareup.moshi.JsonClass

@Entity(tableName = "transactions")
@JsonClass(generateAdapter = true)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amountOriginal: Double,
    val currencyCode: String,
    val amountInLkr: Double,
    val type: String,
    val categoryId: String,
    val paymentMethod: String,
    val note: String = "",
    val timestampMillis: Long = System.currentTimeMillis(),
    val recurringRuleId: Long? = null
) {
    val transactionType: TransactionType
        get() = runCatching { TransactionType.valueOf(type) }.getOrDefault(TransactionType.EXPENSE)
}

@Entity(tableName = "budgets")
@JsonClass(generateAdapter = true)
data class BudgetEntity(
    @PrimaryKey val categoryId: String,
    val limitAmountOriginal: Double,
    val currencyCode: String,
    val limitInLkr: Double,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "recurring_rules")
@JsonClass(generateAdapter = true)
data class RecurringRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amountOriginal: Double,
    val currencyCode: String,
    val amountInLkr: Double,
    val type: String,
    val categoryId: String,
    val paymentMethod: String,
    val frequency: String,
    val nextDueMillis: Long,
    val isActive: Boolean = true,
    val note: String = ""
) {
    val transactionType: TransactionType
        get() = runCatching { TransactionType.valueOf(type) }.getOrDefault(TransactionType.EXPENSE)

    val recurringFrequency: RecurringFrequency
        get() = runCatching { RecurringFrequency.valueOf(frequency) }.getOrDefault(RecurringFrequency.MONTHLY)
}

@Entity(tableName = "exchange_rates")
@JsonClass(generateAdapter = true)
data class ExchangeRateEntity(
    @PrimaryKey val currencyCode: String,
    val lkrPerUnit: Double,
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val isLive: Boolean = false
)

@Entity(tableName = "custom_categories")
@JsonClass(generateAdapter = true)
data class CustomCategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String, // TransactionType.name
    val colorHex: Long = 0xFF0E9F6E
) {
    val transactionType: TransactionType
        get() = runCatching { TransactionType.valueOf(type) }.getOrDefault(TransactionType.EXPENSE)
}

@Entity(tableName = "savings_goals")
@JsonClass(generateAdapter = true)
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetAmountOriginal: Double,
    val savedAmountOriginal: Double = 0.0,
    val currencyCode: String,
    val targetInLkr: Double,
    val savedInLkr: Double = 0.0,
    val deadlineMillis: Long? = null,
    val reminderEnabled: Boolean = false,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)
