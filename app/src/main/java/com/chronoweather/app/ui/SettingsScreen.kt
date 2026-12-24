package com.chronoweather.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronoweather.app.BuildConfig
import com.chronoweather.app.data.SavedPlace
import com.chronoweather.app.data.Settings
import com.chronoweather.app.data.remote.PlaceDto
import com.chronoweather.app.domain.RefreshInterval
import com.chronoweather.app.domain.UnitSystem

@Composable
fun SettingsScreen(
    settings: Settings,
    searchResults: List<PlaceDto>,
    contentPadding: PaddingValues,
    onBack: () -> Unit,
    onUnits: (UnitSystem) -> Unit,
    onInterval: (RefreshInterval) -> Unit,
    onSearch: (String) -> Unit,
    onPlace: (SavedPlace?) -> Unit,
    onRemovePlace: (SavedPlace) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val uri = LocalUriHandler.current
    LazyColumn(Modifier.fillMaxSize(), contentPadding = contentPadding) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                Text("Settings", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        item { Header("Units") }
        items(UnitSystem.entries) { u ->
            Choice(if (u == UnitSystem.METRIC) "Metric (°C, mm, km/h, hPa)" else "Imperial (°F, in, mph, inHg)", settings.units == u) { onUnits(u) }
        }
        item { Header("Background refresh") }
        items(RefreshInterval.entries) { r -> Choice(r.label, settings.refreshInterval == r) { onInterval(r) } }
        item { Header("Location") }
        item { Choice("Use device location", settings.place == null) { onPlace(null) } }
        items(settings.places) { p ->
            Choice(p.name, settings.place == p, onRemove = { onRemovePlace(p) }) { onPlace(p) }
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it; onSearch(it) },
                label = { Text("Search city") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
        items(searchResults, key = { it.id }) { r ->
            val label = listOfNotNull(r.name, r.admin1, r.country).joinToString(", ")
            Text(
                label,
                Modifier.fillMaxWidth().clickable {
                    query = ""
                    onPlace(SavedPlace(r.name, r.latitude, r.longitude))
                }.padding(horizontal = 24.dp, vertical = 12.dp),
            )
        }
        item { HorizontalDivider(Modifier.padding(vertical = 8.dp)) }
        item {
            TextButton(onClick = { uri.openUri(SUPPORT_URL) }, Modifier.padding(horizontal = 8.dp)) {
                Text("☕ Support ChronoWeather (Buy me a coffee)")
            }
        }
        item { TextButton(onClick = { uri.openUri("https://open-meteo.com/") }, Modifier.padding(horizontal = 8.dp)) { Text("Weather data by Open-Meteo.com (CC BY 4.0)") } }
        item { Text("Version ${BuildConfig.VERSION_NAME}", fontSize = 12.sp, modifier = Modifier.padding(16.dp)) }
    }
}

/** Voluntary donations keep the app ad-free (permitted on Open-Meteo's free tier). */
const val SUPPORT_URL = "https://buymeacoffee.com/sysqo82"

@Composable
private fun Header(text: String) {
    Text(text, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp))
}

@Composable
private fun Choice(label: String, selected: Boolean, onRemove: (() -> Unit)? = null, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Column(Modifier.weight(1f)) { Text(label) }
        onRemove?.let { IconButton(onClick = it) { Icon(Icons.Filled.Delete, "Remove $label") } }
    }
}
