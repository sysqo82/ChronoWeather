package com.chronoweather.app.ads

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.chronoweather.app.BuildConfig
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import java.util.concurrent.atomic.AtomicBoolean

/** Google UMP consent flow (GDPR / US state privacy). Ads are initialised only once consent allows it. */
class ConsentManager(private val activity: Activity) {
    private val info: ConsentInformation = UserMessagingPlatform.getConsentInformation(activity)
    private val initialized = AtomicBoolean(false)

    val privacyOptionsRequired: Boolean
        get() = info.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

    fun gather(onReady: (canRequestAds: Boolean) -> Unit) {
        info.requestConsentInfoUpdate(activity, ConsentRequestParameters.Builder().build(), {
            UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { initAds(onReady) }
        }, { initAds(onReady) })
        // Consent from a previous session lets ads start immediately.
        if (info.canRequestAds()) initAds(onReady)
    }

    fun showPrivacyOptions() = UserMessagingPlatform.showPrivacyOptionsForm(activity) { }

    private fun initAds(onReady: (Boolean) -> Unit) {
        if (!info.canRequestAds()) return onReady(false)
        if (initialized.getAndSet(true)) return
        MobileAds.initialize(activity) { onReady(true) }
    }
}

const val BANNER_HEIGHT_DP = 50

/**
 * Single static bottom banner. The slot height is always reserved (no layout shift); a placeholder
 * shows while loading, offline, ad-blocked or without consent.
 */
@Composable
fun BannerAd(enabled: Boolean, modifier: Modifier = Modifier) {
    var loaded by remember { mutableStateOf(false) }
    Box(
        modifier.fillMaxWidth().height(BANNER_HEIGHT_DP.dp).background(Color(0xFF08152B)),
        contentAlignment = Alignment.Center,
    ) {
        if (!loaded) Text("ChronoWeather", color = Color(0x66FFFFFF), fontSize = 12.sp)
        if (enabled) {
            AndroidView(factory = { ctx ->
                AdView(ctx).apply {
                    setAdSize(AdSize.BANNER)
                    adUnitId = BuildConfig.ADMOB_BANNER_ID
                    adListener = object : AdListener() {
                        override fun onAdLoaded() { loaded = true }
                        override fun onAdFailedToLoad(error: LoadAdError) { loaded = false }
                    }
                    loadAd(AdRequest.Builder().build())
                }
            })
        }
    }
}
