# Modernizing a 2023 Compose app with Claude Code: what broke, what I measured

**Date:** 22 December 2026 · **Tool:** Claude Code (Claude Sonnet 5.5) in the terminal · **App:** this repository,
last touched in 2024 · **Branch:** `modernize/2026-stack`

The goal was to bring a working but ageing Jetpack Compose app up to the current toolchain, and to keep honest
numbers while doing it. The headline is not the version table below. It is that **the upgrade built clean, passed
every test and lint, and still crashed the moment the app started**. Only running it showed that.

## Method

1. **Measure first.** Build the untouched `main` and record tests, lint, APK size and warnings.
2. **Small verified steps.** One commit per step, and each ends with the same gate:
   `assembleDebug`, unit tests and lint, then the instrumented tests on an emulator once there is a UI to check.
3. **Look versions up, don't recall them.** Model knowledge ends mid-2026 and this ecosystem moves monthly, so every
   version was read from Maven Central and Google's Maven repository.
4. **Run the app.** An Android 13 emulator (Pixel 8 profile, headless) for screenshots and for the flows the tests
   don't cover.

## Before and after

| | Before (`77adf1e`) | After |
|---|---|---|
| Gradle / AGP | 8.0 / 8.0.0 | 9.9.4 / 9.5.3 |
| Kotlin | 1.8.0, Compose compiler 1.4.5 | 2.4.21, Compose compiler plugin |
| Annotation processing | kapt | KSP 2.3.16 |
| Compose BOM / Material | 2023.03 / M3 1.1 + Material 2 | 2026.12.00 / M3 only |
| Hilt / Room | 2.44 / 2.5.2 | 2.61 / 2.8.5 |
| Retrofit / OkHttp | 2.9.0 / 4.9.1 and 4.5.0 (two versions) | 3.0.0 / 5.5.1 |
| Navigation | string routes, 2.6.0 | type-safe routes, 2.10.2 |
| Image loading | Coil 2.4.0 | Coil 3.7.0 |
| compileSdk / targetSdk / minSdk | 34 / 34 / 21 | 37.2 / 36 / 24 |
| Dependency management | `buildSrc` | version catalog |
| Pre-release dependency | `paging-compose 3.3.0-alpha02` | stable 3.5.3 |
| Unused dependencies | 8 libraries, the SafeArgs plugin, a duplicate logging dependency | removed |
| **Release build** | **does not compile** | **compiles, runs on the emulator** |
| Release APK | none | 1.88 MB (R8 and resource shrinking) |
| Debug APK | 12.65 MB | 15.45 MB |
| Unit tests | 6 | 11 |
| Instrumented tests | 3, never run | 7, run on the emulator, wired into CI |
| Kotlin compiler warnings | 2 | 0 |
| Lint findings | 10 | 9 (2 of them are the deliberate Kotlin pin below) |
| API key in source | yes, in git history | no |

The debug APK grew by about 2.8 MB. I did not investigate it. Debug builds aren't shrunk, so heavier current
libraries show up directly. There is no release baseline to compare with, because the original release build
never compiled.

## The bug the green build hid

After the toolchain upgrade (`2c8f616`), this all passed: clean build, 6 of 6 unit tests, lint, and compiling the
instrumented tests. Then I started the app on the emulator:

```text
IllegalArgumentException: Cannot navigate to startDestination
  route=topNews/{country}/{language}/{source}. Missing required arguments
```

**Cause.** The old graph used a string route with three required arguments and no defaults. To show "no filter" it
navigated to the literal text `{country}/{language}/{source}` and filtered those placeholders back out in a helper.
That worked in Navigation 2.6 and is rejected by 2.10.

**Why nothing caught it.** The existing instrumented tests render single components (`ShowLoading`, `NewsLayout`).
None starts the activity, so none builds the navigation graph.

**Fix (`46adb35`).** Type-safe navigation. Routes are `@Serializable` types, the filters are optional properties, and
an `Article` is a typed argument through a small `NavType` backed by kotlinx.serialization. That replaced Gson and
`URLEncoder` built by hand into the route string.

**Proof that the new test is a real test.** `AppLaunchTest` starts the real `NewsActivity`. I ran it against the
broken commit: **3 of 3 launch tests fail with the exact crash above, while the 3 original component tests still
pass.** On the fixed code all 7 pass.

## What else running the app and reading the build found

Fixed in `6cd4f47`:

- **The release build never compiled.** `API_KEY` was defined for the debug build type only, but `Const.kt` reads it
  for every build type.
- **A NewsAPI key was committed** in `build.gradle.kts`. It is now read from
  `local.properties`, an environment variable or `-PNEWS_API_KEY`. Removing it from the source does not remove it
  from history, so the key still has to be revoked (see below).
- **Release builds logged full HTTP bodies**, and the key header with them: the logging interceptor ran at
  `Level.BODY` unconditionally. It is now debug-only, and the header is redacted either way.
- **Cleartext traffic was allowed** although the API is HTTPS. It is off, and WebView links are upgraded to HTTPS.
- **The README claimed ProGuard for production while minification was off.** R8 is on, with keep rules for the Gson
  models. I ran the release build on the emulator to check that JSON parsing, Room and search survived shrinking.
- **The default country returned no articles** on the day I tested (`country=in` gave `totalResults: 0`, `us` gave 34),
  which left the home screen blank. The default is now `us`.

Fixed in `2c8f616`: inverted status-bar icon colours, a dead pre-Android-6 code path, and a swipe-to-delete that
deleted as a side effect of composition rather than from its callback.

## Decisions and trade-offs

- **Kotlin stays on 2.4.21, not the newest 2.5.x.** Hilt 2.61 rejects Kotlin 2.5 metadata
  (`Provided Metadata instance has version 2.5.0, while maximum supported version is 2.4.0`). The pin is commented
  in `libs.versions.toml`, and Dependabot is told to leave it alone until Hilt supports 2.5.
- **minSdk 21 → 24.** Room 2.8 needs 23 and the Material 3 ripple library needs 24. Android 7.0 is a reasonable
  floor for a demo app in 2026.
- **compileSdk 37.2 but targetSdk 36.** Current Compose and AndroidX require compiling against 37.1 or newer.
  Raising `targetSdk` changes runtime behaviour and deserves its own testing, so lint's `OldTargetApi` warning stays.
- **The article is still passed as JSON in the route.** It is typed and tested with awkward characters, but a very
  large article is still a long string. Passing an id and reading the article from the cache would remove that.
- **The release APK is debug-signed**, so it is for local testing. A store release needs its own keystore.

## What went wrong along the way

- The first Kotlin choice, 2.5.x, failed against Hilt (above).
- My first version of the launch test failed on its own bug: on the Search screen, the text "Search" matches both
  the tab and the search field's placeholder. The app was fine; the assertion was wrong.
- Gradle's built-in download kept timing out here while `curl` worked, so the wrapper distribution was fetched and
  checksum-verified by hand. The project files are unaffected.

## Still open

- Revoke the key that was committed. It is public in the history of `main`.
- The CI workflow has not run on GitHub yet; the commands in it are the ones run locally.
- Move to Kotlin 2.5 once Hilt supports it.
- Proxy the API through a small backend so that no key has to ship inside the APK at all.

## Reproduce

```bash
git checkout 77adf1e && ./gradlew testDebugUnitTest assembleDebug     # before: 6 tests, 12.65 MB debug APK
git checkout modernize/2026-stack
./gradlew testDebugUnitTest lintDebug lintRelease assembleRelease      # after
./gradlew connectedDebugAndroidTest                                    # needs a device or emulator
```

The original build needs JDK 17 and downloads Gradle 8.0 and the 2023-era artifacts.
