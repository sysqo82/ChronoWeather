package com.chronoweather.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronoweather.app.data.local.HourlyEntity
import com.chronoweather.app.domain.UnitFormatter
import com.chronoweather.app.domain.WeatherCondition
import com.chronoweather.app.domain.compassPoint
import com.chronoweather.app.domain.uvLabel
import kotlin.math.roundToInt

private val Track = Color(0x33FFFFFF)
private val UvColors = listOf(Color(0xFF66BB6A), Color(0xFFFFEE58), Color(0xFFFFA726), Color(0xFFEF5350), Color(0xFFAB47BC))

/** Content of the hour sheet: a summary followed by a grid of metric tiles. Expects a dark background. */
@Composable
internal fun HourDetails(h: HourlyEntity, fmt: UnitFormatter, offset: Int) {
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("${formatDay(h.time, offset)}, ${formatHour(h.time, offset)}", color = Dim, fontSize = 14.sp)
                Text(fmt.temp(h.temperature), color = Color.White, fontSize = 64.sp, fontWeight = FontWeight.Light)
                Text(WeatherCondition.fromWmo(h.weatherCode).label, color = Color.White, fontSize = 18.sp)
                Text("Feels like ${fmt.temp(h.apparentTemperature)}", color = Dim, fontSize = 14.sp)
            }
            Image(painterResource(weatherIcon(h.weatherCode, h.isDay)), null, Modifier.size(104.dp))
        }
        TileRow {
            Tile("Precipitation") {
                TileValue("${h.precipitationProbability}%")
                PercentBar(h.precipitationProbability)
                TileNote("Rain ${fmt.rain(h.rain)}")
                TileNote("Snow ${fmt.snow(h.snowfall)}")
            }
            Tile("Wind") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        TileValue(fmt.wind(h.windSpeed))
                        TileNote("${compassPoint(h.windDirection)} (${h.windDirection}°)")
                        TileNote("Gusts ${fmt.wind(h.windGusts)}")
                    }
                    WindCompass(h.windDirection)
                }
            }
        }
        TileRow {
            Tile("UV index") {
                TileValue("%.1f".format(h.uvIndex))
                UvScale(h.uvIndex)
                TileNote(uvLabel(h.uvIndex))
            }
            Tile("Humidity") {
                TileValue("${h.humidity}%")
                PercentBar(h.humidity)
            }
        }
        TileRow {
            Tile("Pressure") { TileValue(fmt.pressure(h.pressure)) }
            Tile("Solar radiation") { TileValue("${h.solarRadiation.roundToInt()} W/m²") }
        }
    }
}

/** Both tiles take the height of the taller one. */
@Composable
private fun TileRow(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        content = content,
    )
}

@Composable
private fun RowScope.Tile(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.weight(1f).fillMaxHeight().background(CardBg, RoundedCornerShape(16.dp)).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(title, color = Dim, fontSize = 12.sp)
        content()
    }
}

@Composable
private fun TileValue(text: String) {
    Text(text, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun TileNote(text: String) {
    Text(text, color = Dim, fontSize = 12.sp)
}

@Composable
private fun PercentBar(percent: Int) {
    Canvas(Modifier.fillMaxWidth().padding(vertical = 4.dp).height(6.dp)) {
        val corner = CornerRadius(size.height / 2)
        drawRoundRect(Track, cornerRadius = corner)
        drawRoundRect(RainBlue, size = Size(size.width * percent.coerceIn(0, 100) / 100, size.height), cornerRadius = corner)
    }
}

/** Marks [uv] on a 0 to 11+ colour scale. */
@Composable
private fun UvScale(uv: Double) {
    Canvas(Modifier.fillMaxWidth().padding(vertical = 4.dp).height(6.dp)) {
        drawRoundRect(Brush.horizontalGradient(UvColors), cornerRadius = CornerRadius(size.height / 2))
        val radius = size.height
        val x = radius + (size.width - 2 * radius) * (uv / 11).toFloat().coerceIn(0f, 1f)
        drawCircle(Color.White, radius, Offset(x, size.height / 2))
    }
}

/** North is marked by the dot; the arrow points where the wind blows TO, like windArrow(). */
@Composable
private fun WindCompass(fromDeg: Int) {
    Canvas(Modifier.size(48.dp)) {
        val stroke = 2.dp.toPx()
        val r = size.minDimension / 2 - stroke
        drawCircle(Track, r, style = Stroke(stroke))
        drawCircle(Dim, stroke, Offset(center.x, center.y - r))
        rotate(fromDeg + 180f) {
            val tip = Offset(center.x, center.y - r * 0.6f)
            drawLine(Color.White, Offset(center.x, center.y + r * 0.6f), tip, stroke, StrokeCap.Round)
            drawLine(Color.White, tip, Offset(center.x - r * 0.28f, center.y - r * 0.25f), stroke, StrokeCap.Round)
            drawLine(Color.White, tip, Offset(center.x + r * 0.28f, center.y - r * 0.25f), stroke, StrokeCap.Round)
        }
    }
}
