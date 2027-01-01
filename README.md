# Kumkum Home — Version 2

A light, fast, private, and safe Android home-screen launcher built with Kotlin and Jetpack Compose.

- **No ads, no tracking, no internet permission** (`0` app permissions).
- **No background services, no wake locks** — light on battery and smooth on mid-range phones.
- **Safe to remove**: uninstalling returns your phone immediately to its previous launcher.
- **English (India)** UI, **portrait only**, **Android 8.0 (API 26)+** (`RenderEffect` blur on Android 12+ with graceful translucent fallback below).

---

## Features

### Version 1 (retained)
- **Launcher core**: `MAIN + HOME + DEFAULT`, `singleTask`, `excludeFromRecents`, plus `LAUNCHER` entry for easy first-open setup.
- **Onboarding setup screen**: Opens Android's default home-app settings; detects when Kumkum Home becomes default and morphs the button into a loader, then draws a checkmark.
- **Pink shooting-stars theme**: Deep-rose-to-soft-blush gradient sky with static white stars and an occasional shooting star every `6–10s` (`~900ms`, paused in background or when screen is off).
- **Rolling clock & greeting**: Large thin time updated via `ACTION_TIME_TICK` (only the changed digit rolls over `250ms`), English (India) day/date, and greeting (`Good morning` / `Good afternoon` / `Good evening` / `Good night, Kumkum`).
- **iPhone-style home screen**: 4-column paged icon grid, sliding pill page dots, and a 4-slot floating frosted glass dock (Phone, Messages, Camera, WhatsApp if installed).
- **App drawer**: Swipe up (`~300ms` spring, home scales to `0.96` and dims), instant glass search pill, 4-column alphabetical grid, Back returns home.
- **Concentric corners everywhere**: `inner radius = outer radius - padding - border width` across the dock, tiles, cards, menus, and sheets.
- **Icon press micro-interaction**: Scales to `0.92` in `90ms`, springs back on release.

### Version 2 (new)
- **Icon packs (ADW / Nova format)**: Parses `appfilter.xml` (and `drawable.xml`) to map component names to pack icons. Choose an installed pack or **Default icons** under **long-press empty home > Customise**. Applies immediately across home, dock, and drawer with a smooth `200ms` crossfade. Missing pack icons fall back cleanly to original icons inside rounded tiles. Saved locally with DataStore; if the pack is uninstalled, falls back quietly to default icons.
- **Single-icon customisation**: Long-press any icon (home, dock, or drawer) for a concentric pink glass menu: **Change icon**, **Reset icon** (when customised), **Add / Remove from home**, **App info**, and **Uninstall**. **Change icon** opens a searchable pack icon grid plus **Choose from gallery** (zero-permission photo picker, center-cropped to a rounded square and saved locally so it survives restarts).
- **iPhone-style Edit Mode**: Long-press an empty home area to start gentle alternating `~2°` jiggle, minus badges to remove icons from home (without uninstalling), and a pink glass menu with **Add Widget** (disabled — coming in Version 3), **Customise**, **Edit Wallpaper**, and **Edit Pages** (page thumbnails with show/hide toggles). Drag icons to rearrange on a page (`~250ms` spring slide-aside), across pages, or into/out of dock slots. Tap empty space or press Back to exit with a soft `200ms` settle.

> **Deferred to future versions**: Widgets, to-do, reminders, music minutes, big message, and study timer are intentionally not part of Version 2.

---

## Requirements

- JDK 17 or 21
- Android SDK (`compileSdk 35`, `build-tools 34.0.0` or `35.0.0`, `platform-tools` / `adb`)
- Gradle 8.8 (`./gradlew` is included)

---

## Build `app-release.apk`

### 1. Create a release keystore (first time only)

```bash
keytool -genkeypair -v \
  -keystore kumkum-release.jks \
  -alias kumkum \
  -keyalg RSA -keysize 2048 \
  -validity 10000
```

> `*.jks`, `*.keystore`, and `keystore.properties` are already in `.gitignore` — never commit signing secrets.

### 2. Add `keystore.properties` in the project root

```properties
storeFile=kumkum-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=kumkum
keyPassword=YOUR_KEY_PASSWORD
```

### 3. Build the release APK

```bash
./gradlew assembleRelease
```

Output path:

```text
app/build/outputs/apk/release/app-release.apk
```

*(Without `keystore.properties`, Gradle outputs `app-release-unsigned.apk`, which must be signed with `apksigner` before installing on a phone. For quick local testing, `./gradlew assembleDebug` builds `app/build/outputs/apk/debug/app-debug.apk`.)*

### Run tests & Lint

```bash
./gradlew testDebugUnitTest lintDebug
```

---

## Install on your phone

**Via USB (`adb`)** (enable Developer Options → USB Debugging):

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

**Via file copy**: Copy `app-release.apk` to your phone, tap it, allow **Install unknown apps** if prompted, and install.

---

## Set as default home app

1. Open **Kumkum Home** after installing.
2. Tap **Set as default home app** on the setup screen.
3. Choose **Kumkum Home** in Android's **Default home app** settings.
4. When you return, the button morphs into a loader, draws a checkmark, and opens your home screen.

*(You can change it anytime in **Settings → Apps → Default apps → Home app**.)*

---

## Remove safely

1. Open **Settings → Apps → Kumkum Home** and tap **Uninstall** (or switch back to your previous launcher in **Settings → Apps → Default apps → Home app** first).
2. Android immediately returns to your previous launcher with no leftover services or system changes.