# Bravest Browser

**A privacy-focused Android browser with an Aether-inspired interface.**

Bravest Browser is a native Kotlin + Jetpack Compose app for Android that combines modern web browsing with privacy controls, tab and bookmark management, downloads, media detection, and magnet/torrent handling.

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack-Compose-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![License](https://img.shields.io/badge/License-TBD-lightgrey)](#license)

## Features

- WebView-based browsing with back, forward, reload, and home navigation
- Regular and private tab modes
- Bookmarks and browsing history
- Privacy Shields with tracker blocking controls and allowlisting
- Download queue and destination management
- Download and network-status monitoring
- Stream/media detection with a media browser sheet
- HTTP, HTTPS, and magnet-link handling
- Desktop/mobile mode switching
- Multiple search engine choices
- Edge-to-edge Material 3 interface
- Foreground notifications for active downloads

## Stack

| Area | Technology |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Build | Gradle Kotlin DSL + Android Gradle Plugin |
| Minimum Android | API 24 (Android 7.0) |
| Target Android | API 36 |
| Network | OkHttp |
| Async | Kotlin Coroutines |
| Media/Downloads | libtorrent4j, Android DocumentFile |
| Tests | JUnit, Espresso, Compose UI Test, Robolectric |

## Requirements

- Android Studio with Android SDK 36.1
- JDK 21
- An Android device or emulator running API 24 or newer
- Gradle 9.3.1 or the included Gradle Wrapper

## Getting Started

1. Clone the repository:

   ```bash
   git clone https://github.com/sonu-999/Bravest-Browser.git
   cd Bravest-Browser
   ```

2. Create a local secrets file:

   ```bash
   cp .env.example .env
   ```

3. Open the project in Android Studio and synchronize Gradle.

4. Build and run the `app` module on an emulator or device:

   ```bash
   ./gradlew :app:assembleDebug
   ```

   Install the generated APK from `app/build/outputs/apk/debug/`.

## Configuration

The project reads local secrets through the Gradle Secrets plugin:

- `.env.example` — committed template
- `.env` — local, git-ignored secrets file

The optional `GEMINI_API_KEY` is documented in `.env.example`. Do not commit API keys or signing credentials.

Release signing can use these environment variables:

- `KEYSTORE_PATH`
- `STORE_PASSWORD`
- `KEY_PASSWORD`
- `VERSION_CODE`
- `VERSION_NAME`

The GitHub Actions release workflow can also generate an ephemeral signing key when repository signing secrets are not configured.

## Project Structure

```text
app/src/main/
├── java/com/example/       Application UI and Kotlin sources
├── res/                    Android resources and themes
└── AndroidManifest.xml     Permissions, activities, and services

app/src/test/               Local unit tests
app/src/androidTest/        Instrumented Android tests
.github/workflows/          Automated release build workflow
gradle/libs.versions.toml   Centralized dependency versions
```

## Testing

Run local unit tests:

```bash
./gradlew test
```

Run all module checks:

```bash
./gradlew check
```

Instrumented tests require an Android device or emulator:

```bash
./gradlew connectedAndroidTest
```

## Release Builds

The release APK can be built manually:

```bash
./gradlew :app:assembleRelease
```

GitHub Actions supports a manual **Build Release APK** workflow and tag-based releases for tags matching `v*`. See the workflow under `.github/workflows/build-release-apk.yml`.

## Contributing

Contributions are welcome. Please review the [contribution guide](CONTRIBUTING.md), open an issue for substantial changes, and submit a focused pull request.

## Security

Please report vulnerabilities privately by following the [security policy](SECURITY.md). Do not publish exploitable details in public issues.

## License

No license is currently declared. Until one is added, the repository is protected by the copyright of its contributors and others should not assume permission to reuse, modify, or distribute the project.
