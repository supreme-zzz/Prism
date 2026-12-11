# Prism — On-Device Icon Pack Studio (Phase 1)

Prism reads the user's installed apps, restyles their icons with a glassmorphism look, compiles an icon pack APK on-device, signs it, and installs it for Android launchers.

Everything runs locally on Android (`minSdk 31`, `targetSdk 34`, `compileSdk 34`) using Kotlin and Jetpack Compose, and builds via GitHub Actions (see `SETUP.md`).

## Phase 1 Scope

Phase 1 establishes the app shell, live frosted-glass theming, shared-element navigation, persisted UI settings, and **Pipeline Steps 1–3** with a Compose icon inspection grid.

## Architecture & File Map

### Build, CI & Docs
- `.github/workflows/build.yml` — GitHub Actions CI (`JDK 17`, `Gradle 8.7`) building debug artifacts on pushes/PRs and signed GitHub Releases on `v*` tags.
- `SETUP.md` — Phone-friendly guide for creating a keystore, setting GitHub Secrets, installing artifacts, and tagging releases.
- `settings.gradle.kts` — Gradle module declaration (`:app`) and Maven repositories.
- `build.gradle.kts` — Top-level plugin declarations (AGP `8.5.2`, Kotlin `2.0.21`, Compose Compiler).
- `gradle/libs.versions.toml` — Centralized dependency and plugin version catalog.
- `app/build.gradle.kts` — Application configuration (`minSdk 31`, `targetSdk 34`, `compileSdk 34`, env-driven signing & versioning).
- `app/proguard-rules.pro` — ProGuard rule placeholder for release builds.
- `app/src/main/AndroidManifest.xml` — Declares `QUERY_ALL_PACKAGES` and `REQUEST_INSTALL_PACKAGES` (Pipeline Step 1) and registers `PrismApp` / `MainActivity`.
- `app/src/main/res/values/strings.xml` — App display name.
- `app/src/main/res/values/themes.xml` — Edge-to-edge dark launch theme.

### Pipeline (One Step per File)
- `app/src/main/java/com/prism/studio/pipeline/step01_permissions/PermissionGate.kt` — **Step 1**: Checks package-query visibility and unknown-source install permission, and builds the system settings intent.
- `app/src/main/java/com/prism/studio/pipeline/step02_discovery/AppDiscovery.kt` — **Step 2**: Queries `PackageManager` on `Dispatchers.IO` for launchable activities (`ACTION_MAIN` + `CATEGORY_LAUNCHER`) and caches the sorted list.
- `app/src/main/java/com/prism/studio/pipeline/step03_extraction/IconExtractor.kt` — **Step 3**: Loads `Drawable` icons on `Dispatchers.IO` into an `LruCache`, normalizing `AdaptiveIconDrawable` (foreground, background, monochrome), `BitmapDrawable`, monochrome-only, and `null` fallback icons to `ARGB_8888` bitmaps.

### State & App Entry
- `app/src/main/java/com/prism/studio/data/SettingsRepository.kt` — DataStore Preferences store for Prism's UI settings (accent color, glass blur strength, background animation toggle/speed, corner roundness, font choice, haptics, AMOLED black mode).
- `app/src/main/java/com/prism/studio/PrismApp.kt` — Application subclass holding the `AppContainer` dependency graph.
- `app/src/main/java/com/prism/studio/MainActivity.kt` — Edge-to-edge host collecting `settingsFlow` and rendering `AnimatedGlassBackground` behind `PrismNavGraph`.

### UI & Navigation
- `app/src/main/java/com/prism/studio/ui/theme/Theme.kt` — Dynamic `PrismTheme` and `LocalPrismStyle` tokens updated immediately on settings change.
- `app/src/main/java/com/prism/studio/ui/components/AnimatedGlassBackground.kt` — 60fps Canvas drifting gradient blobs paused automatically when the lifecycle leaves `RESUMED`.
- `app/src/main/java/com/prism/studio/ui/components/GlassCard.kt` — Frosted glass container with specular top-left border gradient and optional haptic tap feedback.
- `app/src/main/java/com/prism/studio/ui/navigation/PrismNavGraph.kt` — `SharedTransitionLayout` + `NavHost` connecting Main Menu, Reflect (stub), Settings, Others (stub), and the Installed App Icons grid.
- `app/src/main/java/com/prism/studio/ui/screens/MainMenuScreen.kt` — Main menu featuring the 3 primary glass buttons (`Reflect`, `Settings`, `Others`) plus access to the Phase 1 Installed App Icons grid.
- `app/src/main/java/com/prism/studio/ui/screens/AppIconsGridScreen.kt` — `LazyVerticalGrid` displaying all discovered app icons with search filtering and a layer-inspection bottom sheet.
- `app/src/main/java/com/prism/studio/ui/screens/SettingsScreen.kt` — Instant-apply controls for all Prism UI preferences.
- `app/src/main/java/com/prism/studio/ui/screens/StubScreens.kt` — Phase 1 placeholders for `Reflect` (Phase 2/5) and `Others` (Phase 2–6).
