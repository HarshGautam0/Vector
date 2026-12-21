# LAVA Desk 1.1

A simple, lightweight Android home launcher with a clean Windows-inspired desktop layout.

## What's included in this update
- App display name changed to **LAVA Desk**.
- App version updated to **1.1**.
- One launcher panel at a time: Start, Quick Settings, Notes, Calendar or Weather.
- Opening a different launcher panel closes the previous one.
- Tapping the active panel's taskbar button closes it.
- Start menu discovers launchable apps and opens selected apps.
- Desktop shortcuts and taskbar app shortcuts open matching installed apps when found.
- Layout adjusts for portrait, landscape, compact and wider screens.
- Taskbar can scroll horizontally on narrow screens.
- GitHub Actions uploads the APK as `LAVA-Desk-apk`, with filename `LAVA-Desk.apk`.

## Build
Requirements: JDK 17, Android SDK Platform 35, Android Gradle Plugin 8.7.3, Gradle 8.9 or compatible.

From the project root:

```bash
gradle :app:assembleDebug
```

APK output:
`app/build/outputs/apk/debug/app-debug.apk`

GitHub Actions copies it to:
`app/build/outputs/apk/debug/LAVA-Desk.apk`

## Important prototype notes
- Weather and calendar information is sample content.
- Wi-Fi and Bluetooth tiles are visual demo controls and do not change Android system radios.
- The launcher uses adaptive Compose sizing and reflow for common screen sizes, but it has not been tested on every device or display configuration.
- Third-party Android apps launch as normal Android activities; freely resizable app windows depend on Android and device support.
