# Feeling Android app

Native Android MVP for learning Korean signs through quick swipes. The existing
HTML file remains the interaction prototype; this directory is the installable
mobile app.

## Included in this milestone

- Jetpack Compose UI designed for portrait phones and system safe areas
- English, Japanese, and Simplified Chinese interface selection
- Transport and food categories with 40 original learning cards
- Left swipe = `I KNOW`; right swipe = `NOT YET`
- Accessible judgment buttons that duplicate every swipe action
- Answer reveal with Korean, romanization, English meaning, and travel context
- Offline sign images and offline Korean pronunciation audio
- Session summary
- No network, camera, location, contacts, notification, or storage permission

## Open and run

1. Open the `android-app` directory in Android Studio.
2. Use JDK 17 for Gradle (`Settings > Build Tools > Gradle > Gradle JDK`).
3. Select a connected Android phone or create an emulator.
4. Run the `app` configuration.

Command-line debug build:

```powershell
$env:JAVA_HOME='C:\path\to\jdk-17'
$env:ANDROID_HOME='C:\Users\Ming\Android\Sdk'
.\gradlew.bat :app:assembleDebug
```

The generated debug APK is under
`app/build/outputs/apk/debug/app-debug.apk`.

## Play release signing

Never commit a release key or password. Copy `keystore.properties.example` to
`keystore.properties`, point it at the private upload key, and replace all four
values. Then run:

```powershell
.\gradlew.bat :app:bundleRelease
```

The signed bundle will be generated at
`app/build/outputs/bundle/release/app-release.aab`. Without
`keystore.properties`, Gradle can still build an unsigned bundle for local
verification, but it cannot be uploaded to Google Play.

## Current toolchain

- Application ID: `com.feeling.koreansigns`
- Minimum Android: API 26 (Android 8.0)
- Target/compile SDK: API 36 (Android 16)
- App version: `0.1.0` (`versionCode 1`)

The project enables `android.overridePathCheck` because the repository is under
a Korean Windows path. The local SDK also contains a `37.1` platform whose
metadata triggers an AGP lint parser issue, so release lint is temporarily
disabled. Re-enable release lint after the Android SDK/AGP toolchain is aligned.
