# ChronoWeather Release Guide

## 1. Signing
Create `keystore.properties` in the project root (git-ignored):
```
storeFile=release.jks
storePassword=...
keyAlias=chronoweather
keyPassword=...
```
Generate the keystore once: `keytool -genkeypair -v -keystore release.jks -alias chronoweather -keyalg RSA -keysize 2048 -validity 10000`

## 2. Build
`./gradlew bundleRelease` → `app/build/outputs/bundle/release/app-release.aab`

## 3. Play Console
- Store icon: `docs/play_store_icon_512.png`, feature graphic: `docs/feature_graphic_1024x500.png`
- Privacy policy: https://sysqo82.github.io/ChronoWeather/docs/PRIVACY_POLICY.html
- Ads declaration: **Contains ads = No**.
- Advertising ID declaration: **No** (the app does not use the Advertising ID).
- Data Safety:

| Data type | Collected | Shared | Purpose | Optional |
|---|---|---|---|---|
| Approximate location | Yes | Yes (Open-Meteo) | App functionality | Yes |
| Precise location | Yes | Yes (Open-Meteo) | App functionality | Yes |

Data is encrypted in transit (HTTPS). Users can request deletion by uninstalling the app.

- Permissions declared: `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, `INTERNET`, `ACCESS_NETWORK_STATE`
  (plus `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE` merged from WorkManager).

## 4. Open-Meteo licence
The app uses Open-Meteo's **free, non-commercial** API. This is allowed because ChronoWeather has no ads or
subscriptions; voluntary donations (the Buy Me a Coffee link) are permitted. Adding ads or paid features would
require an Open-Meteo commercial plan. Free-tier limits: under 10,000 calls/day, 5,000/hour, 600/minute.
Attribution (CC BY 4.0) is shown on the main screen and in Settings.
