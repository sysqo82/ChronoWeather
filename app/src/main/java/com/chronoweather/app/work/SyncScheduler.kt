package com.chronoweather.app.work

import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import com.chronoweather.app.R
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.chronoweather.app.container
import com.chronoweather.app.domain.RefreshInterval
import java.util.concurrent.TimeUnit

class WeatherSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        // Background apps only get throttled, stale location fixes; a location foreground service gets a fresh one.
        // Allowed right after a widget tap; if the system refuses, sync anyway with whatever fix is available.
        if (ONE_OFF_TAG in tags) runCatching { setForeground(foregroundInfo()) }
        return runCatching { applicationContext.container.sync() }
            .fold({ Result.success() }, {
                // Widget-triggered one-off syncs fail fast so the spinner stops instead of waiting out a backoff.
                if (ONE_OFF_TAG in tags || runAttemptCount >= 3) Result.failure() else Result.retry()
            })
    }

    private fun foregroundInfo(): ForegroundInfo {
        val nm = NotificationManagerCompat.from(applicationContext)
        nm.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_LOW)
                .setName("Weather updates").build(),
        )
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_refresh)
            .setContentTitle("Updating weather…")
            .setOngoing(true)
            .build()
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)
        } else {
            ForegroundInfo(NOTIFICATION_ID, notification)
        }
    }

    private companion object {
        const val CHANNEL_ID = "weather_sync"
        const val NOTIFICATION_ID = 1
    }
}

object SyncScheduler {
    private const val WORK_NAME = "weather_sync"

    fun schedule(context: Context, interval: RefreshInterval) {
        val wm = WorkManager.getInstance(context)
        val minutes = interval.minutes
        if (minutes == null) {
            wm.cancelUniqueWork(WORK_NAME)
            return
        }
        val request = PeriodicWorkRequestBuilder<WeatherSyncWorker>(minutes, TimeUnit.MINUTES)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .addTag(interval.name)
            .build()
        wm.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    /**
     * One-off background sync (e.g. widget refresh icon); repeated taps while running are ignored.
     * No network constraint: it runs immediately and fails fast offline, so the widget spinner stops.
     */
    fun syncNow(context: Context) {
        val request = OneTimeWorkRequestBuilder<WeatherSyncWorker>().addTag(ONE_OFF_TAG).build()
        WorkManager.getInstance(context).enqueueUniqueWork(ONE_OFF_NAME, ExistingWorkPolicy.REPLACE, request)
    }

    private const val ONE_OFF_NAME = "weather_sync_now"
}

private const val ONE_OFF_TAG = "one_off"
