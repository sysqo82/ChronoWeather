package com.chronoweather.app.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.chronoweather.app.container
import com.chronoweather.app.domain.RefreshInterval
import java.util.concurrent.TimeUnit

class WeatherSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result =
        runCatching { applicationContext.container.sync() }
            .fold({ Result.success() }, { if (runAttemptCount < 3) Result.retry() else Result.failure() })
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
}
