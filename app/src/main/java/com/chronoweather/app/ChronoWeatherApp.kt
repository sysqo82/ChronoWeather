package com.chronoweather.app

import android.app.Application
import android.content.Context
import com.chronoweather.app.data.LocationProvider
import com.chronoweather.app.data.PlaceLog
import com.chronoweather.app.data.SettingsRepository
import com.chronoweather.app.data.WeatherRepository
import com.chronoweather.app.data.local.WeatherDatabase
import com.chronoweather.app.data.remote.OpenMeteoApi
import com.chronoweather.app.widget.WidgetRefreshState
import com.chronoweather.app.widget.updateAllWidgets
import com.chronoweather.app.work.SyncScheduler

class AppContainer(private val context: Context) {
    val settings = SettingsRepository(context)
    val dao = WeatherDatabase.create(context).dao()
    val repository = WeatherRepository(OpenMeteoApi.create(), dao, settings, LocationProvider(context), PlaceLog(context))

    /** Fetches fresh data and pushes it to every home screen widget (also stopping any widget spinner). */
    suspend fun sync() {
        try {
            repository.refresh()
        } finally {
            WidgetRefreshState.stop(context)
            updateAllWidgets(context)
        }
    }
}

class ChronoWeatherApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        SyncScheduler.schedule(this, container.settings.settings.value.refreshInterval)
    }
}

val Context.container: AppContainer get() = (applicationContext as ChronoWeatherApp).container
