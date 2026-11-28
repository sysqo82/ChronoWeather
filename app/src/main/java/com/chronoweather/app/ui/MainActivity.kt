package com.chronoweather.app.ui

import android.Manifest
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.chronoweather.app.ads.BannerAd
import com.chronoweather.app.ads.ConsentManager
import com.chronoweather.app.container
import com.chronoweather.app.data.LocationProvider

class MainActivity : ComponentActivity() {
    private val canRequestAds = mutableStateOf(false)
    private lateinit var consent: ConsentManager
    private val viewModel: MainViewModel by viewModels {
        viewModelFactory { initializer { MainViewModel(applicationContext, applicationContext.container) } }
    }

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        viewModel.refresh()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        consent = ConsentManager(this)
        consent.gather { canRequestAds.value = it }

        setContent {
            val vm = viewModel
            val state by vm.state.collectAsStateWithLifecycle()
            val results by vm.searchResults.collectAsStateWithLifecycle()
            var showSettings by rememberSaveable { mutableStateOf(false) }
            BackHandler(showSettings) { showSettings = false }
            val topPadding = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal).asPaddingValues()

            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface {
                    Column(Modifier.fillMaxSize()) {
                        Box(Modifier.weight(1f)) {
                            if (showSettings) {
                                SettingsScreen(
                                    settings = state.settings,
                                    searchResults = results,
                                    privacyOptionsRequired = consent.privacyOptionsRequired,
                                    contentPadding = topPadding,
                                    onBack = { showSettings = false },
                                    onUnits = vm::setUnits,
                                    onInterval = vm::setRefreshInterval,
                                    onSearch = vm::search,
                                    onPlace = vm::choosePlace,
                                    onPrivacyOptions = consent::showPrivacyOptions,
                                )
                            } else {
                                MainScreen(state, vm::refresh, { showSettings = true }, vm::dismissError, topPadding)
                            }
                        }
                        // Docked banner with pre-allocated height: no layout shift.
                        BannerAd(enabled = canRequestAds.value, modifier = Modifier.navigationBarsPadding())
                    }
                }
            }
        }

        if (savedInstanceState == null) startupRefresh()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == ACTION_REFRESH) viewModel.refresh()
    }

    private fun startupRefresh() {
        val needsLocation = container.settings.settings.value.place == null
        if (needsLocation && !hasLocationPermission()) {
            permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
        } else {
            viewModel.refresh()
        }
    }

    private fun hasLocationPermission() =
        LocationProvider(this).hasPermission()

    companion object {
        const val ACTION_REFRESH = "com.chronoweather.app.action.REFRESH"
    }
}
