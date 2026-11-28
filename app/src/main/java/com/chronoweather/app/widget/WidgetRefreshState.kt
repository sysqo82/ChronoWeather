package com.chronoweather.app.widget

import android.content.Context
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Tracks a refresh started from a widget's refresh icon so the widget can show a spinner.
 * Expires after [TIMEOUT_MS] so the spinner can't get stuck if the process dies mid-sync.
 */
object WidgetRefreshState {
    const val TIMEOUT_MS = 60_000L
    private const val KEY = "refresh_started_at"

    private fun prefs(context: Context) = context.getSharedPreferences("widget_state", Context.MODE_PRIVATE)

    private var flow: MutableStateFlow<Boolean>? = null

    /** Live refreshing state, observed by running widget sessions. */
    @Synchronized
    fun refreshing(context: Context): MutableStateFlow<Boolean> =
        flow ?: MutableStateFlow(isRefreshing(context)).also { flow = it }

    fun start(context: Context) {
        prefs(context).edit().putLong(KEY, System.currentTimeMillis()).apply()
        refreshing(context).value = true
    }

    /** Stops the spinner, keeping it visible for at least [MIN_VISIBLE_MS] so fast syncs don't just flash. */
    suspend fun stop(context: Context) {
        val startedAt = prefs(context).getLong(KEY, 0L)
        if (startedAt > 0) delay(remainingVisibleMs(startedAt, System.currentTimeMillis()))
        prefs(context).edit().remove(KEY).apply()
        refreshing(context).value = false
    }

    const val MIN_VISIBLE_MS = 1_000L

    fun remainingVisibleMs(startedAt: Long, now: Long): Long = (MIN_VISIBLE_MS - (now - startedAt)).coerceIn(0, MIN_VISIBLE_MS)

    fun isRefreshing(context: Context): Boolean =
        isActive(prefs(context).getLong(KEY, 0L), System.currentTimeMillis())

    fun isActive(startedAt: Long, now: Long): Boolean = startedAt > 0 && now - startedAt in 0 until TIMEOUT_MS
}
