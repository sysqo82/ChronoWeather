package com.chronoweather.app.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetRefreshStateTest {
    private val start = 1_000_000L

    @Test
    fun notRefreshingWhenNeverStarted() = assertFalse(WidgetRefreshState.isActive(0L, start))

    @Test
    fun refreshingWithinTimeout() {
        assertTrue(WidgetRefreshState.isActive(start, start))
        assertTrue(WidgetRefreshState.isActive(start, start + WidgetRefreshState.TIMEOUT_MS - 1))
    }

    @Test
    fun expiresAfterTimeout() = assertFalse(WidgetRefreshState.isActive(start, start + WidgetRefreshState.TIMEOUT_MS))

    @Test
    fun clockGoingBackwardsIsNotRefreshing() = assertFalse(WidgetRefreshState.isActive(start, start - 1))

    @Test
    fun spinnerStaysVisibleForMinimumTime() {
        assertEquals(1_000L, WidgetRefreshState.remainingVisibleMs(start, start))
        assertEquals(700L, WidgetRefreshState.remainingVisibleMs(start, start + 300))
        assertEquals(0L, WidgetRefreshState.remainingVisibleMs(start, start + 5_000))
        assertEquals(1_000L, WidgetRefreshState.remainingVisibleMs(start, start - 50))
    }
}
