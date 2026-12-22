# News Demo: a Jetpack Compose news reader

[![Android CI](https://github.com/Veer0033/JetpackComposeNewsApp/actions/workflows/android.yml/badge.svg)](https://github.com/Veer0033/JetpackComposeNewsApp/actions/workflows/android.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)
![minSdk](https://img.shields.io/badge/minSdk-24-3DDC84?logo=android&logoColor=white)

Browse top headlines, filter by country, language or source, search, and bookmark articles for offline reading.
MVVM with Jetpack Compose, Hilt, Room, Retrofit and Paging.

> **Modernized in December 2026** from a 2023 stack (Gradle 8.0, Kotlin 1.8, kapt) to Gradle 9.9, AGP 9.5,
> Kotlin 2.4 and KSP, with Claude Code. The upgrade built green and still crashed on launch; the write-up covers
> how that was found, what was fixed and what it measured: **[docs/modernization-2026.md](docs/modernization-2026.md)**.

<p>
  <img src="docs/screenshots/news-light.png" width="19%" alt="Top headlines, light theme">
  <img src="docs/screenshots/news-dark.png" width="19%" alt="Top headlines, dark theme">
  <img src="docs/screenshots/filter.png" width="19%" alt="Filter by country, language or source">
  <img src="docs/screenshots/search.png" width="19%" alt="Search">
  <img src="docs/screenshots/bookmarked.png" width="19%" alt="Bookmarked articles">
</p>

## Features

- **Top headlines** with pull-to-refresh and paging
- **Filter** by country, language or source
- **Search** with debounce
- **Bookmarks** stored in Room, available offline, swipe to delete
- Light and dark theme, edge-to-edge

## Architecture

![MVVM architecture: View, ViewModel, Repository, Room and Retrofit](Assets/JetpackComposeNews_App_MVVM_Arch.png)

| Layer | Where | What it does |
|---|---|---|
| UI | `ui/screens`, `ui/components`, `ui/base` | Compose screens and the type-safe navigation graph |
| ViewModels | `ui/viewmodels` | `StateFlow` UI state, read navigation arguments from `SavedStateHandle` |
| Repository | `data/repository` | Single entry point for network and database |
| Data | `data/network`, `data/database` | Retrofit + Gson for NewsAPI, Room for bookmarks |
| DI | `di` | Hilt modules |

Navigation uses `@Serializable` route types (`TopNews`, `NewsArticle`, ...) instead of route strings, so arguments are
checked at compile time. An `Article` travels as a typed argument through `ArticleNavType`.

## Tech stack

| | |
|---|---|
| Language / build | Kotlin 2.4.21, Gradle 9.9.4, AGP 9.5.3, KSP 2.3.16, version catalog |
| UI | Jetpack Compose (BOM 2026.12.00), Material 3, Navigation Compose 2.10, Coil 3 |
| Async | Coroutines 1.11, Flow, Paging 3.5 |
| DI / data | Hilt 2.61, Room 2.8.5, Retrofit 3.0, OkHttp 5.5, Gson, kotlinx.serialization |
| SDK | compileSdk 37.2, targetSdk 36, minSdk 24, JDK 17 |

Kotlin is pinned to 2.4.x on purpose: Hilt 2.61 cannot read Kotlin 2.5 metadata yet.

## Run it

You need your own free key from [newsapi.org](https://newsapi.org). The key is never stored in source control.

```bash
git clone https://github.com/Veer0033/JetpackComposeNewsApp.git
cd JetpackComposeNewsApp
cp local.properties.example local.properties   # then put your key in NEWS_API_KEY
./gradlew installDebug
```

The key can also come from the `NEWS_API_KEY` environment variable or `-PNEWS_API_KEY=...`.
Without a key the app still builds, but NewsAPI answers 401. Android Studio's own `local.properties` entries
(such as `sdk.dir`) can sit in the same file.

`./gradlew assembleRelease` builds the R8-shrunk release APK. It is signed with the debug key, so it is for local
testing only; a store release needs your own keystore, which must never be committed.

## Tests

| Command | What runs |
|---|---|
| `./gradlew testDebugUnitTest` | 11 unit tests: view models, repository, paging source, URL handling |
| `./gradlew connectedDebugAndroidTest` | 7 instrumented tests on a device or emulator, including `AppLaunchTest`, which starts the real activity and its navigation graph |
| `./gradlew lintDebug lintRelease` | Android lint |

CI runs the build, unit tests and lint, plus the instrumented tests on an emulator.

## Notes and limits

- NewsAPI's free plan is for development and has a daily request limit.
- Article links are opened in a WebView and upgraded from `http://` to `https://`, because cleartext traffic is off.
- Screenshots show live NewsAPI content from when they were taken.
