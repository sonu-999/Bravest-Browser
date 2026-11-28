# Contributing to Bravest Browser

Thank you for helping improve Bravest Browser.

## Before You Start

- Search existing issues and pull requests before opening a new one.
- Open an issue to discuss substantial behavior, architecture, or dependency changes.
- Keep changes focused and preserve the existing Kotlin/Jetpack Compose conventions.

## Development Setup

1. Install Android Studio with JDK 21 and Android SDK 36.
2. Clone the repository and open the project root.
3. Copy `.env.example` to `.env` for local configuration.
4. Sync Gradle and run `app` on API 24 or newer.

Useful Gradle commands:

```bash
./gradlew :app:assembleDebug
./gradlew test
./gradlew check
```

## Making Changes

- Work in a feature branch and keep commits small and descriptive.
- Add or update tests for behavior changes.
- Avoid including API keys, keystores, local SDK paths, or machine-specific files.
- Use AndroidX and Material 3 APIs already used by the project.
- Keep Compose previews and UI code responsive to accessibility and layout changes.

## Pull Requests

Include:

- A clear summary of the change
- Screenshots or screen recordings for user-visible updates
- Testing performed
- Relevant issue links
- Any required signing, permissions, or configuration notes

## Reporting Bugs

Use the bug issue template and include:

- Android version and device model
- App version
- Reproduction steps
- Expected and actual behavior
- Logs or screenshots when safe to share

Please do not attach secrets or private browsing data.
