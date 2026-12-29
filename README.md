# Demo-to-Smartphone

Android utility for read-only device diagnostics and guidance through official recovery routes.

## Features
- Device scan: manufacturer, model, device/product identifiers, Android release, SDK and build fingerprint.
- Demo/LDU indicator: checks common build/product markers; heuristic only, not a definitive hardware test.
- Recovery guidance and shortcuts to Android settings.
- No IMEI writing, identity spoofing, Knox/MDM bypass, or unauthorized firmware flashing.

## Build
Pushes to `main` trigger GitHub Actions. Download the **app-debug** artifact from the completed workflow run.
Local build: JDK 17, Android SDK 35, Gradle 8.9; run `gradle assembleDebug`.
