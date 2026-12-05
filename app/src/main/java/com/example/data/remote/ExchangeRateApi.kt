package com.example.data.remote

import com.example.data.model.SupportedCurrencies
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class ExchangeRateResponse(
    val result: String,
    @Json(name = "base_code") val baseCode: String,
    @Json(name = "time_last_update_unix") val timeLastUpdateUnix: Long? = null,
    val rates: Map<String, Double> = emptyMap()
)

object ExchangeRateMapper {
    /**
     * Converts Retrofit API rates (base LKR -> 1 LKR in foreign units)
     * into normalized LKR-per-1-unit rates for all supported currencies.
     */
    fun parseLkrPerUnitRates(rawRates: Map<String, Double>): Map<String, Double> {
        val result = linkedMapOf<String, Double>()
        SupportedCurrencies.all.forEach { spec ->
            if (spec.code == "LKR") {
                result["LKR"] = 1.0
            } else {
                val perLkr = rawRates[spec.code]
                if (perLkr != null && perLkr > 0.0 && perLkr.isFinite()) {
                    result[spec.code] = 1.0 / perLkr
                }
            }
        }
        return result
    }
}

interface ExchangeRateApi {
    @GET("v6/latest/LKR")
    suspend fun getLatestLkrRates(): ExchangeRateResponse

    companion object {
        private const val BASE_URL = "https://open.er-api.com/"

        fun create(): ExchangeRateApi {
            val client = OkHttpClient.Builder()
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(8, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(ExchangeRateApi::class.java)
        }
    }
}
