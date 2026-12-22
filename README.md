# Float Pane

Float Pane is a Shizuku-powered Android app that opens supported apps in freeform floating windows.

## Features

- Floating sidebar / quick tile / resident service launch modes
- Open selected apps in freeform windows
- Notification-triggered freeform launch
- Shizuku-only control — no root, Xposed, or Sui
- Fully offline: no trackers, no analytics, no crash reporting, no diagnostic logging, and no network permission

## Build

```bash
export JAVA_HOME=/path/to/jdk-17
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:assembleDebug
```

Output:

- `app/build/outputs/apk/debug/app-debug.apk`

## Prebuilt APK

A debug-signed build is included in this repository:

- `apk/FloatPane-debug.apk`

It is also published as a GitHub Release with a direct download link:

- Release page: https://github.com/GhazalyAbiodun/FloatPane/releases/tag/v1.0.0
- Direct APK: https://github.com/GhazalyAbiodun/FloatPane/releases/download/v1.0.0/FloatPane-1.0.0-debug.apk

## Notes

- Package: `io.github.ghazalyabiodun.floatpane`
- Version: 1.0.0
- Requires Android 8.1+ (minSdk 27)
- Requires Shizuku permission for freeform control
- No `INTERNET` permission or network-capable image loader is included
- Some secure/FLAG_SECURE apps may not display correctly without privileged/system integration

## Credits

Portions based on original work by sunshine0523 (GPL-3.0).

## License

GPL-3.0 — see [LICENSE](LICENSE).
