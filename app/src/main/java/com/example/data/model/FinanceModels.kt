package com.example.data.model

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

enum class TransactionType {
    EXPENSE,
    INCOME
}

enum class PaymentMethod(val id: String) {
    CASH("cash"),
    CARD("card"),
    LANKA_QR("lanka_qr"),
    BANK_TRANSFER("bank_transfer");

    companion object {
        fun fromId(id: String): PaymentMethod =
            entries.firstOrNull { it.id == id } ?: CASH
    }
}

enum class TimeframePeriod {
    DAILY,
    MONTHLY,
    YEARLY
}

enum class RecurringFrequency {
    WEEKLY,
    MONTHLY,
    YEARLY
}

enum class AppLanguage(val code: String, val nativeName: String, val isRtl: Boolean = false) {
    ENGLISH("EN", "English"),
    SINHALA("සිං", "සිංහල (Sinhala)"),
    TAMIL("த", "தமிழ் (Tamil)"),
    FRENCH("FR", "Français"),
    GERMAN("DE", "Deutsch"),
    SPANISH("ES", "Español"),
    ITALIAN("IT", "Italiano"),
    ARABIC("AR", "العربية", isRtl = true),
    JAPANESE("JA", "日本語")
}

enum class ThemePreference {
    SYSTEM,
    LIGHT,
    DARK
}

enum class FamilyRole(val key: String) {
    ME("ME"),
    HUSBAND("HUSBAND"),
    WIFE("WIFE"),
    CHILD("CHILD"),
    COUSIN("COUSIN"),
    CUSTOM("CUSTOM");

    companion object {
        fun fromKey(key: String): FamilyRole =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: CUSTOM
    }
}

object ProfileIds {
    const val ALL = "ALL"
    const val DEFAULT_ME = "me"

    val PRESET_COLORS: List<Long> = listOf(
        0xFF102A43L,
        0xFF0E9F6EL,
        0xFF7C3AEDL,
        0xFFD97706L,
        0xFF0284C7L,
        0xFFDB2777L
    )
}

data class CurrencySpec(
    val code: String,
    val symbol: String,
    val englishName: String,
    val sinhalaName: String,
    val tamilName: String,
    val defaultLkrPerUnit: Double,
    val decimalPlaces: Int = 2,
    val flagBadge: String,
    val translations: Map<AppLanguage, String> = emptyMap()
) {
    fun displayName(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> englishName
        AppLanguage.SINHALA -> sinhalaName
        AppLanguage.TAMIL -> tamilName
        else -> translations[language] ?: englishName
    }
}

object SupportedCurrencies {
    val LKR = CurrencySpec(
        "LKR", "Rs.", "Sri Lankan Rupee", "ශ්‍රී ලංකා රුපියල්", "இலங்கை ரூபாய்", 1.0, 2, "LK",
        mapOf(
            AppLanguage.FRENCH to "Roupie sri-lankaise",
            AppLanguage.GERMAN to "Sri-Lanka-Rupie",
            AppLanguage.SPANISH to "Rupia de Sri Lanka",
            AppLanguage.ITALIAN to "Rupia dello Sri Lanka",
            AppLanguage.ARABIC to "روبية سريلانكية",
            AppLanguage.JAPANESE to "スリランカ・ルピー"
        )
    )
    val EUR = CurrencySpec(
        "EUR", "€", "Euro", "යුරෝ", "யூரோ", 315.0, 2, "EU",
        mapOf(
            AppLanguage.FRENCH to "Euro",
            AppLanguage.GERMAN to "Euro",
            AppLanguage.SPANISH to "Euro",
            AppLanguage.ITALIAN to "Euro",
            AppLanguage.ARABIC to "يورو",
            AppLanguage.JAPANESE to "ユーロ"
        )
    )
    val USD = CurrencySpec(
        "USD", "$", "US Dollar", "ඇමරිකානු ඩොලර්", "அமெரிக்க டாலர்", 295.0, 2, "US",
        mapOf(
            AppLanguage.FRENCH to "Dollar américain",
            AppLanguage.GERMAN to "US-Dollar",
            AppLanguage.SPANISH to "Dólar estadounidense",
            AppLanguage.ITALIAN to "Dollaro statunitense",
            AppLanguage.ARABIC to "دولار أمريكي",
            AppLanguage.JAPANESE to "米ドル"
        )
    )
    val GBP = CurrencySpec(
        "GBP", "£", "British Pound", "බ්‍රිතාන්‍ය පවුම්", "பிரிட்டிஷ் பவுண்ட்", 374.0, 2, "GB",
        mapOf(
            AppLanguage.FRENCH to "Livre sterling",
            AppLanguage.GERMAN to "Britisches Pfund",
            AppLanguage.SPANISH to "Libra esterlina",
            AppLanguage.ITALIAN to "Sterlina britannica",
            AppLanguage.ARABIC to "جنيه إسترليني",
            AppLanguage.JAPANESE to "英ポンド"
        )
    )
    val AUD = CurrencySpec(
        "AUD", "A$", "Australian Dollar", "ඕස්ට්‍රේලියානු ඩොලර්", "ஆஸ்திரேலிய டாலர்", 192.0, 2, "AU",
        mapOf(
            AppLanguage.FRENCH to "Dollar australien",
            AppLanguage.GERMAN to "Australischer Dollar",
            AppLanguage.SPANISH to "Dólar australiano",
            AppLanguage.ITALIAN to "Dollaro australiano",
            AppLanguage.ARABIC to "دولار أسترالي",
            AppLanguage.JAPANESE to "豪ドル"
        )
    )
    val CAD = CurrencySpec(
        "CAD", "C$", "Canadian Dollar", "කැනේඩියානු ඩොලර්", "கனடிய டாலர்", 211.0, 2, "CA",
        mapOf(
            AppLanguage.FRENCH to "Dollar canadien",
            AppLanguage.GERMAN to "Kanadischer Dollar",
            AppLanguage.SPANISH to "Dólar canadiense",
            AppLanguage.ITALIAN to "Dollaro canadese",
            AppLanguage.ARABIC to "دولار كندي",
            AppLanguage.JAPANESE to "カナダドル"
        )
    )
    val INR = CurrencySpec(
        "INR", "₹", "Indian Rupee", "ඉන්දියානු රුපියල්", "இந்திய ரூபாய்", 3.48, 2, "IN",
        mapOf(
            AppLanguage.FRENCH to "Roupie indienne",
            AppLanguage.GERMAN to "Indische Rupie",
            AppLanguage.SPANISH to "Rupia india",
            AppLanguage.ITALIAN to "Rupia indiana",
            AppLanguage.ARABIC to "روبية هندية",
            AppLanguage.JAPANESE to "インド・ルピー"
        )
    )
    val SGD = CurrencySpec(
        "SGD", "S$", "Singapore Dollar", "සිංගප්පූරු ඩොලර්", "சிங்கப்பூர் டாலர்", 220.0, 2, "SG",
        mapOf(
            AppLanguage.FRENCH to "Dollar de Singapour",
            AppLanguage.GERMAN to "Singapur-Dollar",
            AppLanguage.SPANISH to "Dólar de Singapur",
            AppLanguage.ITALIAN to "Dollaro di Singapore",
            AppLanguage.ARABIC to "دولار سنغافوري",
            AppLanguage.JAPANESE to "シンガポールドル"
        )
    )
    val AED = CurrencySpec(
        "AED", "AED ", "UAE Dirham", "එමිරේට්ස් ඩිරාම්", "ஐக்கிய அரபு திர்ஹம்", 80.32, 2, "AE",
        mapOf(
            AppLanguage.FRENCH to "Dirham des Émirats",
            AppLanguage.GERMAN to "VAE-Dirham",
            AppLanguage.SPANISH to "Dírham de EAU",
            AppLanguage.ITALIAN to "Dirham EAU",
            AppLanguage.ARABIC to "درهم إماراتي",
            AppLanguage.JAPANESE to "UAEディルハム"
        )
    )
    val JPY = CurrencySpec(
        "JPY", "¥", "Japanese Yen", "ජපන් යෙන්", "ஜப்பானிய யென்", 1.96, 0, "JP",
        mapOf(
            AppLanguage.FRENCH to "Yen japonais",
            AppLanguage.GERMAN to "Japanischer Yen",
            AppLanguage.SPANISH to "Yen japonés",
            AppLanguage.ITALIAN to "Yen giapponese",
            AppLanguage.ARABIC to "ين ياباني",
            AppLanguage.JAPANESE to "日本円"
        )
    )

    val all: List<CurrencySpec> = listOf(LKR, EUR, USD, GBP, AUD, CAD, INR, SGD, AED, JPY)

    fun byCode(code: String): CurrencySpec =
        all.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: LKR

    fun formatAmount(
        amountInLkr: Double,
        targetCurrencyCode: String,
        ratesLkrPerUnit: Map<String, Double>,
        language: AppLanguage,
        showPlusSign: Boolean = false
    ): String {
        val spec = byCode(targetCurrencyCode)
        val lkrPerUnit = ratesLkrPerUnit[spec.code]?.takeIf { it > 0.0 } ?: spec.defaultLkrPerUnit
        val converted = amountInLkr / lkrPerUnit
        return formatRawCurrency(converted, spec, language, showPlusSign)
    }

    fun formatRawCurrency(
        amount: Double,
        spec: CurrencySpec,
        language: AppLanguage,
        showPlusSign: Boolean = false
    ): String {
        val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = spec.decimalPlaces
            maximumFractionDigits = spec.decimalPlaces
            isGroupingUsed = true
        }
        val sign = when {
            amount < -0.0001 -> "-"
            showPlusSign && amount > 0.0001 -> "+"
            else -> ""
        }
        val symbol = when {
            spec.code == "LKR" && language == AppLanguage.SINHALA -> "රු. "
            spec.code == "LKR" && language == AppLanguage.TAMIL -> "ரூ. "
            spec.code == "LKR" -> "Rs. "
            else -> spec.symbol
        }
        return "$sign$symbol${formatter.format(abs(amount))}"
    }

    fun convertToLkr(
        originalAmount: Double,
        currencyCode: String,
        ratesLkrPerUnit: Map<String, Double>
    ): Double {
        val spec = byCode(currencyCode)
        val lkrPerUnit = ratesLkrPerUnit[spec.code]?.takeIf { it > 0.0 } ?: spec.defaultLkrPerUnit
        return originalAmount * lkrPerUnit
    }

    fun convertBetween(
        amount: Double,
        fromCurrencyCode: String,
        toCurrencyCode: String,
        ratesLkrPerUnit: Map<String, Double>
    ): Double {
        if (fromCurrencyCode.equals(toCurrencyCode, ignoreCase = true)) return amount
        val inLkr = convertToLkr(amount, fromCurrencyCode, ratesLkrPerUnit)
        val targetSpec = byCode(toCurrencyCode)
        val targetLkrPerUnit = ratesLkrPerUnit[targetSpec.code]?.takeIf { it > 0.0 }
            ?: targetSpec.defaultLkrPerUnit
        return inLkr / targetLkrPerUnit
    }

    fun exchangeRateBetween(
        fromCurrencyCode: String,
        toCurrencyCode: String,
        ratesLkrPerUnit: Map<String, Double>
    ): Double = convertBetween(1.0, fromCurrencyCode, toCurrencyCode, ratesLkrPerUnit)
}
