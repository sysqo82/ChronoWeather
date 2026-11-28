<p align="center">
  <img src="docs/play_store_icon_512.png" width="128" alt="ChronoWeather icon" />
</p>

<h1 align="center">ChronoWeather</h1>
<p align="center"><b>Hourly Forecasts &amp; Widgets</b><br/>
A fast, native Android weather app with no API keys, no pop-ups and no paywalls.</p>

<p align="center">
  <img alt="Platform" src="https://img.shields.io/badge/platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white" />
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white" />
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack-Compose%20%2B%20Glance-4285F4?logo=jetpackcompose&logoColor=white" />
  <img alt="Data" src="https://img.shields.io/badge/data-Open--Meteo-FF8800" />
</p>

---

## ✨ Features

- **48-hour timeline:** a smooth horizontal carousel with icons, rain chance and a continuous temperature curve.
- **Hourly detail sheet:** tap any hour for rain and snow amounts, wind direction and gusts, humidity, pressure, UV index and solar radiation.
- **7-day forecast:** daily highs and lows, conditions and rain chance.
- **Animated sky:** the background shifts to match the current weather, day or night.
- **Metric and Imperial:** °C/°F, mm/in, km/h/mph and hPa/inHg, applied across the app and widgets.
- **Your location or any city:** GPS, or search any place in the world.
- **Home screen widgets** (ad-free):
  - **Compact Hourly (4×1):** the next 6 hours.
  - **Extended Dashboard (4×2):** current conditions plus an 8-hour timeline with rain and wind.
  - Tap the refresh icon to open the app and fetch fresh data straight away.
- **Background refresh:** every 15 min, 30 min, 1 h or 3 h, or manual only.
- **Works offline:** the last forecast is cached on the device.
- **Respectful ads:** one static banner at the bottom. No interstitials, no video, no pop-ups.

## 🧱 Tech stack

| Layer | Technology |
|---|---|
| UI | Jetpack Compose, Material 3 |
| Widgets | Jetpack Glance |
| Networking | Retrofit, kotlinx.serialization, OkHttp |
| Persistence | Room (forecast cache), SharedPreferences (settings) |
| Background work | WorkManager |
| Location | Google Play Services Fused Location |
| Ads & consent | Google Mobile Ads (AdMob), Google UMP |
| Weather data | [Open-Meteo](https://open-meteo.com) forecast and geocoding APIs |

## 🗂️ Project structure

```
app/src/main/java/com/chronoweather/app/
├── ChronoWeatherApp.kt     # Application + manual dependency container
├── ads/                    # UMP consent manager, bottom banner
├── data/                   # Repositories, location, mapper
│   ├── local/              # Room entities, DAO, database
│   └── remote/             # Open-Meteo API + DTOs
├── domain/                 # Units, conversions, WMO conditions, refresh intervals
├── ui/                     # MainActivity, ViewModel, Compose screens
├── widget/                 # Glance widgets + receivers
└── work/                   # Background sync worker and scheduler
```

All values are stored in metric and converted only when displayed.

## 🚀 Getting started

**Requirements:** Android Studio (latest stable), JDK 17, Android SDK 35.

1. Clone the repo and open the root folder in Android Studio (**File → Open**).
2. Let Gradle sync, then pick a device and press **▶ Run**.

From the command line:

```bash
./gradlew assembleDebug        # build a debug APK
./gradlew test                 # run unit tests
./gradlew bundleRelease        # build a release AAB (needs signing, see below)
```

## ⚙️ Configuration

| Setting | Where | Notes |
|---|---|---|
| AdMob App ID / Banner ID | `gradle.properties` (`admobAppId`, `admobBannerId`) | Debug builds always use Google's **test** banner. |
| Release signing | `keystore.properties` (git-ignored) | See [docs/RELEASE.md](docs/RELEASE.md). |

## 🔒 Privacy

ChronoWeather sends coordinates only to Open-Meteo to get forecasts, and keeps all app data on the device. Ads are served only after consent where the law requires it, and the widgets contain no ads or tracking.
Read the full [Privacy Policy](https://sysqo82.github.io/ChronoWeather/docs/PRIVACY_POLICY.html).

## 📦 Releasing

Signing, the Play Console Data Safety answers and the AdMob setup are documented in [docs/RELEASE.md](docs/RELEASE.md).

## 🙏 Attribution

Weather data by [Open-Meteo.com](https://open-meteo.com/), licensed under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).
