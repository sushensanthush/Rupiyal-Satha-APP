package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles ORDER BY CASE WHEN id = 'me' THEN 0 ELSE 1 END, createdAtMillis ASC")
    fun observeAllProfiles(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM user_profiles ORDER BY CASE WHEN id = 'me' THEN 0 ELSE 1 END, createdAtMillis ASC")
    suspend fun getAllProfilesOnce(): List<UserProfileEntity>

    @Query("SELECT * FROM user_profiles WHERE id = :id LIMIT 1")
    suspend fun getProfileByIdOnce(id: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(profiles: List<UserProfileEntity>)

    @Query("DELETE FROM user_profiles WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM user_profiles")
    suspend fun deleteAll()
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestampMillis DESC, id DESC")
    fun observeAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY timestampMillis DESC, id DESC")
    suspend fun getAllTransactionsOnce(): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE profileId = :profileId ORDER BY timestampMillis DESC, id DESC")
    suspend fun getTransactionsForProfileOnce(profileId: String): List<TransactionEntity>

    @Query(
        "SELECT * FROM transactions WHERE type = 'EXPENSE' AND timestampMillis >= :monthStartMillis AND timestampMillis < :monthEndMillis"
    )
    suspend fun getMonthlyExpensesAllOnce(
        monthStartMillis: Long,
        monthEndMillis: Long
    ): List<TransactionEntity>

    @Query(
        "SELECT * FROM transactions WHERE profileId = :profileId AND type = 'EXPENSE' AND timestampMillis >= :monthStartMillis AND timestampMillis < :monthEndMillis"
    )
    suspend fun getMonthlyExpensesForProfileOnce(
        profileId: String,
        monthStartMillis: Long,
        monthEndMillis: Long
    ): List<TransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<TransactionEntity>)

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query("UPDATE transactions SET profileId = :targetProfileId WHERE profileId = :oldProfileId")
    suspend fun reassignProfile(oldProfileId: String, targetProfileId: String)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()
}

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budgets ORDER BY CASE WHEN categoryId = 'ALL' THEN 0 ELSE 1 END, categoryId ASC")
    fun observeAllBudgets(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets")
    suspend fun getAllBudgetsOnce(): List<BudgetEntity>

    @Query("SELECT * FROM budgets WHERE profileId = :profileId")
    suspend fun getBudgetsForProfileOnce(profileId: String): List<BudgetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(budget: BudgetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(budgets: List<BudgetEntity>)

    @Query("DELETE FROM budgets WHERE profileId = :profileId AND categoryId = :categoryId")
    suspend fun deleteByProfileAndCategory(profileId: String, categoryId: String)

    @Query("DELETE FROM budgets WHERE profileId = :profileId")
    suspend fun deleteByProfileId(profileId: String)

    @Query("DELETE FROM budgets")
    suspend fun deleteAll()
}

@Dao
interface RecurringRuleDao {
    @Query("SELECT * FROM recurring_rules ORDER BY isActive DESC, nextDueMillis ASC")
    fun observeAllRules(): Flow<List<RecurringRuleEntity>>

    @Query("SELECT * FROM recurring_rules")
    suspend fun getAllRulesOnce(): List<RecurringRuleEntity>

    @Query("SELECT * FROM recurring_rules WHERE profileId = :profileId")
    suspend fun getRulesForProfileOnce(profileId: String): List<RecurringRuleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rule: RecurringRuleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rules: List<RecurringRuleEntity>)

    @Update
    suspend fun update(rule: RecurringRuleEntity)

    @Query("UPDATE recurring_rules SET profileId = :targetProfileId WHERE profileId = :oldProfileId")
    suspend fun reassignProfile(oldProfileId: String, targetProfileId: String)

    @Query("DELETE FROM recurring_rules WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM recurring_rules")
    suspend fun deleteAll()
}

@Dao
interface ExchangeRateDao {
    @Query("SELECT * FROM exchange_rates")
    fun observeAllRates(): Flow<List<ExchangeRateEntity>>

    @Query("SELECT * FROM exchange_rates")
    suspend fun getAllRatesOnce(): List<ExchangeRateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(rates: List<ExchangeRateEntity>)
}

@Dao
interface CustomCategoryDao {
    @Query("SELECT * FROM custom_categories ORDER BY name ASC")
    fun observeAllCustomCategories(): Flow<List<CustomCategoryEntity>>

    @Query("SELECT * FROM custom_categories")
    suspend fun getAllCustomCategoriesOnce(): List<CustomCategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(category: CustomCategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CustomCategoryEntity>)

    @Query("DELETE FROM custom_categories WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM custom_categories")
    suspend fun deleteAll()
}

@Dao
interface SavingsGoalDao {
    @Query("SELECT * FROM savings_goals ORDER BY createdAtMillis DESC")
    fun observeAllGoals(): Flow<List<SavingsGoalEntity>>

    @Query("SELECT * FROM savings_goals ORDER BY createdAtMillis DESC")
    suspend fun getAllGoalsOnce(): List<SavingsGoalEntity>

    @Query("SELECT * FROM savings_goals WHERE profileId = :profileId ORDER BY createdAtMillis DESC")
    suspend fun getGoalsForProfileOnce(profileId: String): List<SavingsGoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goal: SavingsGoalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(goals: List<SavingsGoalEntity>)

    @Update
    suspend fun update(goal: SavingsGoalEntity)

    @Query("UPDATE savings_goals SET profileId = :targetProfileId WHERE profileId = :oldProfileId")
    suspend fun reassignProfile(oldProfileId: String, targetProfileId: String)

    @Query("DELETE FROM savings_goals WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM savings_goals")
    suspend fun deleteAll()
}

@Database(
    entities = [
        UserProfileEntity::class,
        TransactionEntity::class,
        BudgetEntity::class,
        RecurringRuleEntity::class,
        ExchangeRateEntity::class,
        CustomCategoryEntity::class,
        SavingsGoalEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class RupiyalSathaDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun recurringRuleDao(): RecurringRuleDao
    abstract fun exchangeRateDao(): ExchangeRateDao
    abstract fun customCategoryDao(): CustomCategoryDao
    abstract fun savingsGoalDao(): SavingsGoalDao

    companion object {
        @Volatile
        private var INSTANCE: RupiyalSathaDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `custom_categories` (
                        `id` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `type` TEXT NOT NULL,
                        `colorHex` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `savings_goals` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `targetAmountOriginal` REAL NOT NULL,
                        `savedAmountOriginal` REAL NOT NULL,
                        `currencyCode` TEXT NOT NULL,
                        `targetInLkr` REAL NOT NULL,
                        `savedInLkr` REAL NOT NULL,
                        `deadlineMillis` INTEGER,
                        `reminderEnabled` INTEGER NOT NULL,
                        `note` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `user_profiles` (
                        `id` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `roleKey` TEXT NOT NULL,
                        `colorHex` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("ALTER TABLE `transactions` ADD COLUMN `profileId` TEXT NOT NULL DEFAULT 'me'")
                db.execSQL("ALTER TABLE `recurring_rules` ADD COLUMN `profileId` TEXT NOT NULL DEFAULT 'me'")
                db.execSQL("ALTER TABLE `savings_goals` ADD COLUMN `profileId` TEXT NOT NULL DEFAULT 'me'")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `budgets_new` (
                        `categoryId` TEXT NOT NULL,
                        `limitAmountOriginal` REAL NOT NULL,
                        `currencyCode` TEXT NOT NULL,
                        `limitInLkr` REAL NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL,
                        `profileId` TEXT NOT NULL DEFAULT 'me',
                        PRIMARY KEY(`profileId`, `categoryId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `budgets_new` (`categoryId`, `limitAmountOriginal`, `currencyCode`, `limitInLkr`, `updatedAtMillis`, `profileId`)
                    SELECT `categoryId`, `limitAmountOriginal`, `currencyCode`, `limitInLkr`, `updatedAtMillis`, 'me' FROM `budgets`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `budgets`")
                db.execSQL("ALTER TABLE `budgets_new` RENAME TO `budgets`")
            }
        }

        fun getInstance(context: Context): RupiyalSathaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RupiyalSathaDatabase::class.java,
                    "rupiyal_satha_local.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
