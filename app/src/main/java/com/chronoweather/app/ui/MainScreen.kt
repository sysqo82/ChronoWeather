package com.chronoweather.app.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronoweather.app.data.local.HourlyEntity
import com.chronoweather.app.domain.UnitFormatter
import com.chronoweather.app.domain.WeatherCondition
import com.chronoweather.app.domain.compassPoint
import com.chronoweather.app.domain.windArrow
import kotlin.math.roundToInt

private val CardBg = Color(0x1FFFFFFF)
private val Dim = Color(0xFFCFD8E3)
private val RainBlue = Color(0xFF81D4FA)

/** Deep, saturated gradients only, so white and light-blue text always keeps strong contrast. */
private fun skyColors(code: Int, isDay: Boolean): List<Color> = when {
    !isDay -> listOf(Color(0xFF0B1D3A), Color(0xFF1A2E5A))
    else -> when (WeatherCondition.fromWmo(code)) {
        WeatherCondition.CLEAR, WeatherCondition.MAINLY_CLEAR -> listOf(Color(0xFF0D47A1), Color(0xFF1565C0))
        WeatherCondition.OVERCAST, WeatherCondition.FOG -> listOf(Color(0xFF263238), Color(0xFF37474F))
        WeatherCondition.RAIN -> listOf(Color(0xFF102A43), Color(0xFF243B53))
        WeatherCondition.SNOW -> listOf(Color(0xFF2C3E50), Color(0xFF3D5A73))
        WeatherCondition.THUNDERSTORM -> listOf(Color(0xFF1A1A2E), Color(0xFF311B92))
    }
}

/** Slowly drifting gradient that matches the current sky status. */
@Composable
private fun AmbientBackground(code: Int, isDay: Boolean, content: @Composable () -> Unit) {
    val shift by rememberInfiniteTransition(label = "sky").animateFloat(
        0f, 1f, infiniteRepeatable(tween(12000, easing = LinearEasing), RepeatMode.Reverse), label = "shift",
    )
    val colors = skyColors(code, isDay)
    Box(
        Modifier.fillMaxSize().background(
            Brush.linearGradient(colors, start = Offset(0f, 0f), end = Offset(800f * (1 + shift), 2400f * (1 - shift / 2))),
        ),
    ) { content() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    state: UiState,
    onRefresh: () -> Unit,
    onSettings: () -> Unit,
    onDismissError: () -> Unit,
    contentPadding: PaddingValues,
) {
    val meta = state.meta
    val fmt = UnitFormatter(state.settings.units)
    val offset = meta?.utcOffsetSeconds ?: 0
    var selected by remember { mutableStateOf<HourlyEntity?>(null) }

    AmbientBackground(meta?.currentWeatherCode ?: 0, meta?.currentIsDay ?: true) {
        PullToRefreshBox(isRefreshing = state.refreshing, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            meta?.locationName ?: "ChronoWeather",
                            color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f).padding(start = 8.dp),
                        )
                        IconButton(onClick = onRefresh) { Icon(Icons.Default.Refresh, "Refresh", tint = Color.White) }
                        IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, "Settings", tint = Color.White) }
                    }
                    if (state.refreshing) LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = 16.dp))
                    state.error?.let {
                        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(it, color = Color(0xFFFFCDD2), modifier = Modifier.weight(1f), fontSize = 13.sp)
                            TextButton(onClick = onDismissError) { Text("OK", color = Color.White) }
                        }
                    }
                }
                if (meta == null) {
                    item {
                        Text(
                            if (state.refreshing) "Loading forecast…" else "No forecast yet. Tap refresh.",
                            color = Color.White, modifier = Modifier.padding(24.dp),
                        )
                    }
                    return@LazyColumn
                }
                item { Hero(state, fmt) }
                item { Timeline(state.hourly, fmt, offset) { selected = it } }
                item { DailyCard(state, fmt) }
                item {
                    Text(
                        "Weather data by Open-Meteo.com",
                        color = Dim, fontSize = 11.sp, modifier = Modifier.fillMaxWidth().padding(8.dp),
                    )
                }
            }
        }
    }

    selected?.let { hour ->
        ModalBottomSheet(
            onDismissRequest = { selected = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            HourDetails(hour, fmt, offset)
        }
    }
}

@Composable
private fun Hero(state: UiState, fmt: UnitFormatter) {
    val meta = state.meta ?: return
    val today = state.daily.firstOrNull()
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Image(painterResource(weatherIcon(meta.currentWeatherCode, meta.currentIsDay)), null, Modifier.size(96.dp))
        Text(fmt.temp(meta.currentTemperature), color = Color.White, fontSize = 72.sp, fontWeight = FontWeight.Light)
        Text(WeatherCondition.fromWmo(meta.currentWeatherCode).label, color = Color.White, fontSize = 18.sp)
        Text("Feels like ${fmt.temp(meta.currentApparentTemperature)}", color = Dim, fontSize = 14.sp)
        today?.let {
            Text("H ${fmt.temp(it.temperatureMax)}  ·  L ${fmt.temp(it.temperatureMin)}", color = Color.White, fontSize = 14.sp)
            Text(
                "Sunrise ${formatHour(it.sunrise, meta.utcOffsetSeconds)}  ·  Sunset ${formatHour(it.sunset, meta.utcOffsetSeconds)}",
                color = Dim, fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun Timeline(hours: List<HourlyEntity>, fmt: UnitFormatter, offset: Int, onSelect: (HourlyEntity) -> Unit) {
    if (hours.isEmpty()) return
    val min = hours.minOf { it.temperature }
    val max = hours.maxOf { it.temperature }
    Column(Modifier.padding(horizontal = 16.dp).background(CardBg, RoundedCornerShape(16.dp)).padding(vertical = 12.dp)) {
        Text("Next 48 hours", color = Dim, fontSize = 13.sp, modifier = Modifier.padding(start = 12.dp, bottom = 8.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 8.dp)) {
            itemsIndexed(hours) { i, h ->
                Column(
                    Modifier.width(60.dp).clickable { onSelect(h) }.padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(formatHour(h.time, offset), color = Dim, fontSize = 12.sp)
                    Image(painterResource(weatherIcon(h.weatherCode, h.isDay)), null, Modifier.size(32.dp).padding(vertical = 4.dp))
                    Text("${h.precipitationProbability}%", color = RainBlue, fontSize = 11.sp)
                    TempCurve(hours.getOrNull(i - 1)?.temperature, h.temperature, hours.getOrNull(i + 1)?.temperature, min, max)
                    Text(fmt.temp(h.temperature), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/** One segment of the continuous temperature curve; neighbouring cells join at their shared midpoint. */
@Composable
private fun TempCurve(prev: Double?, cur: Double, next: Double?, min: Double, max: Double) {
    Canvas(Modifier.fillMaxWidth().height(36.dp)) {
        val range = (max - min).takeIf { it > 0 } ?: 1.0
        fun y(t: Double) = (size.height * 0.85f - (t - min) / range * size.height * 0.7f).toFloat()
        val mid = Offset(size.width / 2, y(cur))
        prev?.let { drawLine(Color.White, Offset(0f, y((it + cur) / 2)), mid, strokeWidth = 4f) }
        next?.let { drawLine(Color.White, mid, Offset(size.width, y((it + cur) / 2)), strokeWidth = 4f) }
        drawCircle(Color(0xFFFFD233), radius = 6f, center = mid)
    }
}

@Composable
private fun DailyCard(state: UiState, fmt: UnitFormatter) {
    val offset = state.meta?.utcOffsetSeconds ?: 0
    Card(
        Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBg),
    ) {
        Column(Modifier.padding(12.dp)) {
            Text("7-day forecast", color = Dim, fontSize = 13.sp)
            state.daily.forEachIndexed { i, d ->
                if (i > 0) HorizontalDivider(color = Color(0x22FFFFFF))
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (i == 0) "Today" else formatDay(d.date, offset), color = Color.White, modifier = Modifier.width(72.dp))
                    Image(painterResource(weatherIcon(d.weatherCode, true)), null, Modifier.size(28.dp))
                    Text(
                        WeatherCondition.fromWmo(d.weatherCode).label, color = Dim, fontSize = 13.sp,
                        modifier = Modifier.weight(1f).padding(start = 8.dp),
                    )
                    Text("${d.precipitationProbabilityMax}%", color = RainBlue, fontSize = 12.sp, modifier = Modifier.width(40.dp))
                    Text(fmt.temp(d.temperatureMax), color = Color.White, modifier = Modifier.width(40.dp))
                    Text(fmt.temp(d.temperatureMin), color = Dim, modifier = Modifier.width(40.dp))
                }
            }
        }
    }
}

@Composable
private fun HourDetails(h: HourlyEntity, fmt: UnitFormatter, offset: Int) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 32.dp)) {
        Text(
            "${formatHour(h.time, offset)} · ${WeatherCondition.fromWmo(h.weatherCode).label}",
            fontSize = 20.sp, fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(12.dp))
        DetailRow("Temperature", fmt.temp(h.temperature))
        DetailRow("Feels like", fmt.temp(h.apparentTemperature))
        DetailRow("Precipitation chance", "${h.precipitationProbability}%")
        DetailRow("Rain", fmt.rain(h.rain))
        DetailRow("Snowfall", fmt.snow(h.snowfall))
        DetailRow("Wind", "${windArrow(h.windDirection)} ${fmt.wind(h.windSpeed)} ${compassPoint(h.windDirection)} (${h.windDirection}°)")
        DetailRow("Gusts", fmt.wind(h.windGusts))
        DetailRow("Humidity", "${h.humidity}%")
        DetailRow("Pressure", fmt.pressure(h.pressure))
        DetailRow("UV index", "%.1f".format(h.uvIndex))
        DetailRow("Solar radiation", "${h.solarRadiation.roundToInt()} W/m²")
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(label, modifier = Modifier.weight(1f))
        Text(value, fontWeight = FontWeight.Medium)
    }
}
