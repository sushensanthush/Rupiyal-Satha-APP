package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocalGroceryStore
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class FinanceCategory(
    val id: String,
    val type: TransactionType,
    val englishName: String,
    val sinhalaName: String,
    val icon: ImageVector,
    val color: Color,
    val translations: Map<AppLanguage, String> = emptyMap()
) {
    fun displayName(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> englishName
        AppLanguage.SINHALA -> sinhalaName
        else -> translations[language] ?: englishName
    }
}

object CategoryCatalog {
    val expenseCategories = listOf(
        FinanceCategory(
            "food", TransactionType.EXPENSE, "Food & Dining", "ආහාර සහ පාන", Icons.Rounded.Fastfood, Color(0xFFD9534F),
            mapOf(
                AppLanguage.TAMIL to "உணவு மற்றும் பானம்",
                AppLanguage.FRENCH to "Repas & Boissons",
                AppLanguage.GERMAN to "Essen & Trinken",
                AppLanguage.SPANISH to "Comida y Bebida",
                AppLanguage.ITALIAN to "Cibo e Bevande",
                AppLanguage.ARABIC to "الطعام والمشروبات",
                AppLanguage.JAPANESE to "食事・外食"
            )
        ),
        FinanceCategory(
            "groceries", TransactionType.EXPENSE, "Groceries", "සිල්ලර බඩු", Icons.Rounded.LocalGroceryStore, Color(0xFF2E8B57),
            mapOf(
                AppLanguage.TAMIL to "மளிகைப் பொருட்கள்",
                AppLanguage.FRENCH to "Courses",
                AppLanguage.GERMAN to "Lebensmittel",
                AppLanguage.SPANISH to "Supermercado",
                AppLanguage.ITALIAN to "Spesa Alimentare",
                AppLanguage.ARABIC to "البقالة",
                AppLanguage.JAPANESE to "食料品"
            )
        ),
        FinanceCategory(
            "transport", TransactionType.EXPENSE, "Transport & Fuel", "ප්‍රවාහන සහ ඉන්ධන", Icons.Rounded.DirectionsBus, Color(0xFFE08E26),
            mapOf(
                AppLanguage.TAMIL to "போக்குவரத்து & எரிபொருள்",
                AppLanguage.FRENCH to "Transport & Carburant",
                AppLanguage.GERMAN to "Transport & Kraftstoff",
                AppLanguage.SPANISH to "Transporte y Combustible",
                AppLanguage.ITALIAN to "Trasporti e Carburante",
                AppLanguage.ARABIC to "المواصلات والوقود",
                AppLanguage.JAPANESE to "交通・燃料"
            )
        ),
        FinanceCategory(
            "utilities", TransactionType.EXPENSE, "Utility & Bills", "විදුලි / ජල / බිල්පත්", Icons.Rounded.Bolt, Color(0xFF0E9F6E),
            mapOf(
                AppLanguage.TAMIL to "மின்சாரம் & பில்கள்",
                AppLanguage.FRENCH to "Services & Factures",
                AppLanguage.GERMAN to "Strom, Wasser & Nebenkosten",
                AppLanguage.SPANISH to "Servicios y Facturas",
                AppLanguage.ITALIAN to "Utenze e Bollette",
                AppLanguage.ARABIC to "المرافق والفواتير",
                AppLanguage.JAPANESE to "公共料金・光熱費"
            )
        ),
        FinanceCategory(
            "housing", TransactionType.EXPENSE, "Housing & Rent", "නිවාස සහ කුලී", Icons.Rounded.Home, Color(0xFF1D4ED8),
            mapOf(
                AppLanguage.TAMIL to "வீடு & வாடகை",
                AppLanguage.FRENCH to "Logement & Loyer",
                AppLanguage.GERMAN to "Wohnen & Miete",
                AppLanguage.SPANISH to "Vivienda y Alquiler",
                AppLanguage.ITALIAN to "Casa e Affitto",
                AppLanguage.ARABIC to "السكن والإيجار",
                AppLanguage.JAPANESE to "住居・家賃"
            )
        ),
        FinanceCategory(
            "shopping", TransactionType.EXPENSE, "Shopping", "සාප්පු සවාරි", Icons.Rounded.ShoppingBag, Color(0xFFAA336A),
            mapOf(
                AppLanguage.TAMIL to "ஷாப்பிங்",
                AppLanguage.FRENCH to "Achats",
                AppLanguage.GERMAN to "Einkaufen",
                AppLanguage.SPANISH to "Compras",
                AppLanguage.ITALIAN to "Acquisti",
                AppLanguage.ARABIC to "التسوق",
                AppLanguage.JAPANESE to "買い物"
            )
        ),
        FinanceCategory(
            "health", TransactionType.EXPENSE, "Health & Care", "සෞඛ්‍ය සහ ඖෂධ", Icons.Rounded.MedicalServices, Color(0xFF0284C7),
            mapOf(
                AppLanguage.TAMIL to "மருத்துவம் & நலம்",
                AppLanguage.FRENCH to "Santé & Soins",
                AppLanguage.GERMAN to "Gesundheit",
                AppLanguage.SPANISH to "Salud y Cuidado",
                AppLanguage.ITALIAN to "Salute e Cure",
                AppLanguage.ARABIC to "الصحة والعناية",
                AppLanguage.JAPANESE to "医療・健康"
            )
        ),
        FinanceCategory(
            "education", TransactionType.EXPENSE, "Education", "අධ්‍යාපන", Icons.Rounded.School, Color(0xFF5A4FCF),
            mapOf(
                AppLanguage.TAMIL to "கல்வி",
                AppLanguage.FRENCH to "Éducation",
                AppLanguage.GERMAN to "Bildung",
                AppLanguage.SPANISH to "Educación",
                AppLanguage.ITALIAN to "Istruzione",
                AppLanguage.ARABIC to "التعليم",
                AppLanguage.JAPANESE to "教育"
            )
        ),
        FinanceCategory(
            "family", TransactionType.EXPENSE, "Family & Gifts", "පවුල සහ තෑගි", Icons.Rounded.CardGiftcard, Color(0xFFB5651D),
            mapOf(
                AppLanguage.TAMIL to "குடும்பம் & பரிசுகள்",
                AppLanguage.FRENCH to "Famille & Cadeaux",
                AppLanguage.GERMAN to "Familie & Geschenke",
                AppLanguage.SPANISH to "Familia y Regalos",
                AppLanguage.ITALIAN to "Famiglia e Regali",
                AppLanguage.ARABIC to "العائلة والهدايا",
                AppLanguage.JAPANESE to "家族・贈り物"
            )
        ),
        FinanceCategory(
            "entertainment", TransactionType.EXPENSE, "Entertainment", "විනෝදාස්වාදය", Icons.Rounded.Movie, Color(0xFF7D3C98),
            mapOf(
                AppLanguage.TAMIL to "பொழுதுபோக்கு",
                AppLanguage.FRENCH to "Loisirs",
                AppLanguage.GERMAN to "Unterhaltung",
                AppLanguage.SPANISH to "Entretenimiento",
                AppLanguage.ITALIAN to "Intrattenimento",
                AppLanguage.ARABIC to "الترفيه",
                AppLanguage.JAPANESE to "娯楽"
            )
        ),
        FinanceCategory(
            "travel", TransactionType.EXPENSE, "Travel", "සංචාර", Icons.Rounded.Flight, Color(0xFF2874A6),
            mapOf(
                AppLanguage.TAMIL to "பயணம்",
                AppLanguage.FRENCH to "Voyage",
                AppLanguage.GERMAN to "Reisen",
                AppLanguage.SPANISH to "Viajes",
                AppLanguage.ITALIAN to "Viaggi",
                AppLanguage.ARABIC to "السفر",
                AppLanguage.JAPANESE to "旅行"
            )
        ),
        FinanceCategory(
            "other_expense", TransactionType.EXPENSE, "Other Expense", "වෙනත් වියදම්", Icons.Rounded.MoreHoriz, Color(0xFF64748B),
            mapOf(
                AppLanguage.TAMIL to "பிற செலவுகள்",
                AppLanguage.FRENCH to "Autres dépenses",
                AppLanguage.GERMAN to "Sonstige Ausgaben",
                AppLanguage.SPANISH to "Otros gastos",
                AppLanguage.ITALIAN to "Altre spese",
                AppLanguage.ARABIC to "مصاريف أخرى",
                AppLanguage.JAPANESE to "その他の支出"
            )
        )
    )

    val incomeCategories = listOf(
        FinanceCategory(
            "salary", TransactionType.INCOME, "Salary & Wages", "වැටුප්", Icons.Rounded.Payments, Color(0xFF0E9F6E),
            mapOf(
                AppLanguage.TAMIL to "சம்பளம்",
                AppLanguage.FRENCH to "Salaire",
                AppLanguage.GERMAN to "Gehalt & Lohn",
                AppLanguage.SPANISH to "Salario",
                AppLanguage.ITALIAN to "Stipendio",
                AppLanguage.ARABIC to "الراتب",
                AppLanguage.JAPANESE to "給与"
            )
        ),
        FinanceCategory(
            "freelance", TransactionType.INCOME, "Business & Side", "ව්‍යාපාර සහ නිදහස් සේවා", Icons.Rounded.LaptopMac, Color(0xFF2E7D32),
            mapOf(
                AppLanguage.TAMIL to "வணிகம் & சுயதொழில்",
                AppLanguage.FRENCH to "Entreprise & Freelance",
                AppLanguage.GERMAN to "Geschäft & Nebeneinkommen",
                AppLanguage.SPANISH to "Negocios y Freelance",
                AppLanguage.ITALIAN to "Affari e Freelance",
                AppLanguage.ARABIC to "الأعمال والعمل الحر",
                AppLanguage.JAPANESE to "事業・副業"
            )
        ),
        FinanceCategory(
            "remittance", TransactionType.INCOME, "Remittance", "විදේශ ප්‍රේෂණ", Icons.Rounded.Public, Color(0xFF00796B),
            mapOf(
                AppLanguage.TAMIL to "வெளிநாட்டு பணம்",
                AppLanguage.FRENCH to "Transfert international",
                AppLanguage.GERMAN to "Überweisung",
                AppLanguage.SPANISH to "Remesas",
                AppLanguage.ITALIAN to "Rimesse",
                AppLanguage.ARABIC to "التحويلات",
                AppLanguage.JAPANESE to "海外送金"
            )
        ),
        FinanceCategory(
            "investment", TransactionType.INCOME, "Interest & Profit", "ආයෝජන සහ පොලී", Icons.Rounded.TrendingUp, Color(0xFF0284C7),
            mapOf(
                AppLanguage.TAMIL to "வட்டி & லாபம்",
                AppLanguage.FRENCH to "Intérêts & Profits",
                AppLanguage.GERMAN to "Zinsen & Gewinn",
                AppLanguage.SPANISH to "Intereses y Ganancias",
                AppLanguage.ITALIAN to "Interessi e Profitti",
                AppLanguage.ARABIC to "الفوائد والأرباح",
                AppLanguage.JAPANESE to "利息・投資"
            )
        ),
        FinanceCategory(
            "bonus", TransactionType.INCOME, "Gifts & Bonus", "තෑගි සහ ප්‍රසාද", Icons.Rounded.AccountBalance, Color(0xFF1D4ED8),
            mapOf(
                AppLanguage.TAMIL to "பரிசு & போனஸ்",
                AppLanguage.FRENCH to "Cadeaux & Prime",
                AppLanguage.GERMAN to "Geschenke & Bonus",
                AppLanguage.SPANISH to "Regalos y Bonos",
                AppLanguage.ITALIAN to "Regali e Bonus",
                AppLanguage.ARABIC to "الهدايا والمكافآت",
                AppLanguage.JAPANESE to "賞与・贈与"
            )
        ),
        FinanceCategory(
            "other_income", TransactionType.INCOME, "Other Income", "වෙනත් ආදායම්", Icons.Rounded.MoreHoriz, Color(0xFF5D6D7E),
            mapOf(
                AppLanguage.TAMIL to "பிற வருமானம்",
                AppLanguage.FRENCH to "Autres revenus",
                AppLanguage.GERMAN to "Sonstige Einnahmen",
                AppLanguage.SPANISH to "Otros ingresos",
                AppLanguage.ITALIAN to "Altri redditi",
                AppLanguage.ARABIC to "دخل آخر",
                AppLanguage.JAPANESE to "その他の収入"
            )
        )
    )

    val all: List<FinanceCategory> = expenseCategories + incomeCategories

    fun byId(
        id: String,
        type: TransactionType = TransactionType.EXPENSE,
        customCategories: List<com.example.data.local.CustomCategoryEntity> = emptyList()
    ): FinanceCategory {
        all.firstOrNull { it.id == id }?.let { return it }
        customCategories.firstOrNull { it.id == id }?.let { custom ->
            return FinanceCategory(
                id = custom.id,
                type = custom.transactionType,
                englishName = custom.name,
                sinhalaName = custom.name,
                icon = Icons.Rounded.ShoppingBag,
                color = Color(custom.colorHex)
            )
        }
        return if (type == TransactionType.INCOME) incomeCategories.last() else expenseCategories.last()
    }

    fun forType(
        type: TransactionType,
        customCategories: List<com.example.data.local.CustomCategoryEntity> = emptyList()
    ): List<FinanceCategory> {
        val base = if (type == TransactionType.INCOME) incomeCategories else expenseCategories
        val customMapped = customCategories
            .filter { it.transactionType == type }
            .map { custom ->
                FinanceCategory(
                    id = custom.id,
                    type = custom.transactionType,
                    englishName = custom.name,
                    sinhalaName = custom.name,
                    icon = Icons.Rounded.ShoppingBag,
                    color = Color(custom.colorHex)
                )
            }
        return base + customMapped
    }
}

