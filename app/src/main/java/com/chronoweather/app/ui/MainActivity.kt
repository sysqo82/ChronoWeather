package com.chronoweather.app.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import android.graphics.Color as AndroidColor
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.ui.graphics.Color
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
import com.chronoweather.app.container
import com.chronoweather.app.data.LocationProvider

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels {
        viewModelFactory { initializer { MainViewModel(applicationContext, applicationContext.container) } }
    }

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        viewModel.refresh()
        requestBackgroundLocationOnce()
    }

    private val backgroundLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    /** Lets widget/background syncs read the current location. Asked once, after foreground access is granted. */
    private fun requestBackgroundLocationOnce() {
        val prefs = getSharedPreferences("permissions", MODE_PRIVATE)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || prefs.getBoolean("bg_asked", false)) return
        if (!hasLocationPermission() || container.settings.settings.value.place != null) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED) return
        prefs.edit().putBoolean("bg_asked", true).apply()
        backgroundLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Dark backgrounds everywhere: always light system bar icons.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )

        setContent {
            val vm = viewModel
            val state by vm.state.collectAsStateWithLifecycle()
            val results by vm.searchResults.collectAsStateWithLifecycle()
            var showSettings by rememberSaveable { mutableStateOf(false) }
            BackHandler(showSettings) { showSettings = false }
            // Status bar (incl. camera cutout) and navigation bar get opaque strips; content stays between them.
            val insets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal).asPaddingValues()

            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.fillMaxSize()) {
                        Spacer(
                            Modifier.fillMaxWidth()
                                .windowInsetsTopHeight(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                                .background(SYSTEM_BAR_COLOR),
                        )
                        Box(Modifier.weight(1f).imePadding()) {
                            if (showSettings) {
                                SettingsScreen(
                                    settings = state.settings,
                                    searchResults = results,
                                    contentPadding = insets,
                                    onBack = { showSettings = false },
                                    onUnits = vm::setUnits,
                                    onInterval = vm::setRefreshInterval,
                                    onSearch = vm::search,
                                    onPlace = vm::choosePlace,
                                    onRemovePlace = vm::removePlace,
                                )
                            } else {
                                MainScreen(state, vm::refresh, { showSettings = true }, vm::dismissError, insets)
                            }
                        }
                        Spacer(
                            Modifier.fillMaxWidth()
                                .windowInsetsBottomHeight(WindowInsets.navigationBars)
                                .background(SYSTEM_BAR_COLOR),
                        )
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
            requestBackgroundLocationOnce()
        }
    }

    private fun hasLocationPermission() =
        LocationProvider(this).hasPermission()

    companion object {
        const val ACTION_REFRESH = "com.chronoweather.app.action.REFRESH"
        private val SYSTEM_BAR_COLOR = Color(0xFF08152B)
    }
}
