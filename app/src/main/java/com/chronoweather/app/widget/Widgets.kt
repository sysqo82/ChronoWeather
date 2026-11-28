package com.chronoweather.app.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.chronoweather.app.R
import com.chronoweather.app.container
import com.chronoweather.app.data.local.ForecastMetaEntity
import com.chronoweather.app.data.local.HourlyEntity
import com.chronoweather.app.domain.UnitFormatter
import com.chronoweather.app.domain.windArrow
import com.chronoweather.app.ui.MainActivity
import com.chronoweather.app.ui.currentHourStart
import com.chronoweather.app.ui.formatHour
import com.chronoweather.app.ui.weatherIcon

private val BG = Color(0xE60B1D3A)
private val WHITE = ColorProvider(Color.White)
private val DIM = ColorProvider(Color(0xFFB0C4DE))
private val RAIN = ColorProvider(Color(0xFF4FC3F7))

private data class WidgetData(val meta: ForecastMetaEntity?, val hours: List<HourlyEntity>, val fmt: UnitFormatter)

private suspend fun load(context: Context, hours: Int): WidgetData {
    val c = context.container
    return WidgetData(
        c.dao.getMeta(),
        c.dao.getHourlyFrom(currentHourStart(), hours),
        UnitFormatter(c.settings.settings.value.units),
    )
}

/** Opens the main activity in the foreground and triggers an immediate sync. */
private fun refreshIntent(context: Context) =
    Intent(context, MainActivity::class.java).setAction(MainActivity.ACTION_REFRESH)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)

private fun style(size: TextUnit, color: ColorProvider = WHITE, bold: Boolean = false) =
    TextStyle(color = color, fontSize = size, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)

@Composable
private fun RefreshIcon(context: Context) {
    Image(
        provider = ImageProvider(R.drawable.ic_refresh),
        contentDescription = "Refresh",
        modifier = GlanceModifier.size(20.dp).clickable(actionStartActivity(refreshIntent(context))),
    )
}

@Composable
private fun Container(content: @Composable () -> Unit) {
    Box(GlanceModifier.fillMaxSize().background(BG).cornerRadius(16.dp).padding(8.dp)) { content() }
}

@Composable
private fun EmptyState(context: Context) {
    Row(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        Text("Tap refresh to load weather", style = style(12.sp), modifier = GlanceModifier.defaultWeight())
        RefreshIcon(context)
    }
}

class CompactHourlyWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = load(context, 6)
        provideContent {
            Container {
                if (data.hours.isEmpty()) {
                    EmptyState(context)
                } else {
                    Row(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                        data.hours.forEach { h ->
                            Column(GlanceModifier.defaultWeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(formatHour(h.time, data.meta?.utcOffsetSeconds ?: 0), style = style(10.sp, DIM))
                                Image(ImageProvider(weatherIcon(h.weatherCode, h.isDay)), null, GlanceModifier.size(18.dp))
                                Text("${h.precipitationProbability}%", style = style(9.sp, RAIN))
                                Text(data.fmt.temp(h.temperature), style = style(12.sp, bold = true))
                            }
                        }
                        Column(GlanceModifier.fillMaxHeight()) { RefreshIcon(context) }
                    }
                }
            }
        }
    }
}

class ExtendedDashboardWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = load(context, 8)
        provideContent {
            Container {
                val meta = data.meta
                if (meta == null || data.hours.isEmpty()) {
                    EmptyState(context)
                } else {
                    Row(GlanceModifier.fillMaxSize()) {
                        Column(GlanceModifier.width(96.dp).fillMaxHeight()) {
                            Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    ImageProvider(weatherIcon(meta.currentWeatherCode, meta.currentIsDay)), null,
                                    GlanceModifier.size(28.dp),
                                )
                                Spacer(GlanceModifier.defaultWeight())
                                RefreshIcon(context)
                            }
                            Text(data.fmt.temp(meta.currentTemperature), style = style(26.sp, bold = true))
                            Text(meta.locationName, style = style(11.sp), maxLines = 1)
                            Text("Feels ${data.fmt.temp(meta.currentApparentTemperature)}", style = style(10.sp, DIM))
                        }
                        Spacer(GlanceModifier.width(6.dp))
                        Row(GlanceModifier.defaultWeight().fillMaxHeight(), verticalAlignment = Alignment.CenterVertically) {
                            data.hours.forEach { h ->
                                Column(GlanceModifier.defaultWeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(formatHour(h.time, meta.utcOffsetSeconds).take(2), style = style(10.sp, DIM))
                                    Image(ImageProvider(weatherIcon(h.weatherCode, h.isDay)), null, GlanceModifier.size(18.dp))
                                    Text(data.fmt.temp(h.temperature), style = style(11.sp, bold = true))
                                    Spacer(GlanceModifier.height(2.dp))
                                    Text(data.fmt.rain(h.rain).substringBefore(' '), style = style(9.sp, RAIN))
                                    Text(windArrow(h.windDirection), style = style(11.sp))
                                    Text(data.fmt.wind(h.windSpeed).substringBefore(' '), style = style(9.sp, DIM))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

class CompactHourlyWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CompactHourlyWidget()
}

class ExtendedDashboardWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ExtendedDashboardWidget()
}

suspend fun updateAllWidgets(context: Context) {
    CompactHourlyWidget().updateAll(context)
    ExtendedDashboardWidget().updateAll(context)
}
