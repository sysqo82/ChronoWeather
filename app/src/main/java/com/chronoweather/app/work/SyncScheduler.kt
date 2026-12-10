package com.chronoweather.app.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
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
    override suspend fun doWork(): Result =
        runCatching { applicationContext.container.sync() }
            .fold({ Result.success() }, {
                // Widget-triggered one-off syncs fail fast so the spinner stops instead of waiting out a backoff.
                if (ONE_OFF_TAG in tags || runAttemptCount >= 3) Result.failure() else Result.retry()
            })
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
