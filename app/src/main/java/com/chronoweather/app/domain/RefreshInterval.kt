package com.chronoweather.app.domain

enum class RefreshInterval(val label: String, val minutes: Long?) {
    M15("15 minutes", 15),
    M30("30 minutes", 30),
    H1("1 hour", 60),
    H3("3 hours", 180),
    MANUAL("Manual only", null),
}
