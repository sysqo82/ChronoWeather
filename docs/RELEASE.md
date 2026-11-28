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

## 2. AdMob production IDs
IDs live in the root `gradle.properties` (`admobAppId`, `admobBannerId`). The App ID is used in all builds;
the real banner unit only in release — debug builds always load Google's test banner.
Configure the GDPR and US state messages in AdMob › Privacy & messaging.

## 3. Build
`./gradlew bundleRelease` → `app/build/outputs/bundle/release/app-release.aab`

## 4. Play Console
- Store icon: `docs/play_store_icon_512.png`
- Privacy policy: host `docs/PRIVACY_POLICY.md` publicly and link it.
- Ads declaration: **Contains ads = Yes**.
- Data Safety:

| Data type | Collected | Shared | Purpose | Optional |
|---|---|---|---|---|
| Approximate location | Yes | Yes (Open-Meteo, AdMob) | App functionality, Advertising | Yes |
| Precise location | Yes | Yes (Open-Meteo) | App functionality | Yes |
| Device or other IDs (Ad ID) | Yes | Yes (Google AdMob) | Advertising | Consent-based |
| App interactions / diagnostics | Yes (AdMob SDK) | Yes (Google) | Advertising, Analytics | No |

Data is encrypted in transit (HTTPS). Users can request deletion by uninstalling the app.

- Permissions declared: `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, `AD_ID`, `INTERNET`, `ACCESS_NETWORK_STATE`.
- Open-Meteo attribution (CC BY 4.0) is shown on the main screen and in Settings. Commercial use of the free Open-Meteo API is restricted; check https://open-meteo.com/en/pricing before public release.
