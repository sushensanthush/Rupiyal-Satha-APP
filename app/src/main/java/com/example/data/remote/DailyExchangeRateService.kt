package com.example.data.remote

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.IBinder
import com.example.data.local.ExchangeRateEntity
import com.example.data.local.RupiyalSathaDatabase
import com.example.data.local.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

class DailyExchangeRateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        DailyExchangeRateService.startSync(context)
    }
}

object DailyExchangeRateScheduler {
    const val DAILY_INTERVAL_MILLIS = 24L * 60L * 60L * 1000L
    private const val REQUEST_CODE_DAILY_FX = 3101

    fun isDailyRefreshDue(
        lastSyncMillis: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (lastSyncMillis <= 0L) return true
        return (nowMillis - lastSyncMillis) >= DAILY_INTERVAL_MILLIS
    }

    fun scheduleDailySync(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, DailyExchangeRateReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_DAILY_FX,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val firstTrigger = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 7)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            firstTrigger.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun cancelDailySync(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, DailyExchangeRateReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_DAILY_FX,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}

/**
 * Android Service that fetches daily LKR exchange rates using Retrofit ([ExchangeRateApi])
 * and stores them directly in Jetpack DataStore ([UserPreferencesRepository]) as well as
 * syncing the local Room exchange-rate cache for currency conversion calculations.
 */
class DailyExchangeRateService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val force = intent?.getBooleanExtra(EXTRA_FORCE, false) ?: false
        serviceScope.launch {
            runCatching {
                fetchAndStoreDailyRates(applicationContext, force = force)
            }
            stopSelfResult(startId)
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_FORCE = "extra_force_sync"

        fun startSync(context: Context, force: Boolean = false) {
            val appContext = context.applicationContext
            val intent = Intent(appContext, DailyExchangeRateService::class.java).apply {
                putExtra(EXTRA_FORCE, force)
            }
            val started = runCatching {
                appContext.startService(intent)
                true
            }.getOrDefault(false)

            if (!started) {
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    runCatching { fetchAndStoreDailyRates(appContext, force = force) }
                }
            }
        }

        suspend fun fetchAndStoreDailyRates(
            context: Context,
            force: Boolean = false,
            api: ExchangeRateApi = ExchangeRateApi.create()
        ): Boolean {
            val prefsRepo = UserPreferencesRepository(context)
            val currentPrefs = prefsRepo.preferences.first()
            if (!force && !currentPrefs.autoFetchRates) return false
            if (!force && !DailyExchangeRateScheduler.isDailyRefreshDue(currentPrefs.lastRateSyncMillis)) {
                return true
            }

            val now = System.currentTimeMillis()
            return try {
                val response = api.getLatestLkrRates()
                if (response.result.equals("success", ignoreCase = true) && response.rates.isNotEmpty()) {
                    val parsedRates = ExchangeRateMapper.parseLkrPerUnitRates(response.rates)
                    if (parsedRates.isNotEmpty()) {
                        prefsRepo.saveExchangeRates(
                            ratesLkrPerUnit = parsedRates,
                            timestampMillis = now,
                            wasLive = true
                        )
                        val entities = parsedRates.map { (code, lkrPerUnit) ->
                            ExchangeRateEntity(
                                currencyCode = code,
                                lkrPerUnit = lkrPerUnit,
                                updatedAtMillis = now,
                                isLive = true
                            )
                        }
                        RupiyalSathaDatabase.getInstance(context).exchangeRateDao().upsertAll(entities)
                        return true
                    }
                }
                prefsRepo.updateRateSyncStatus(now, wasLive = false)
                false
            } catch (_: Throwable) {
                prefsRepo.updateRateSyncStatus(now, wasLive = false)
                false
            }
        }
    }
}
