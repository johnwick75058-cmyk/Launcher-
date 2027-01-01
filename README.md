# Kumkum Home — Version 3

A light, fast, private, and safe Android home-screen launcher built with Kotlin and Jetpack Compose.

- **No ads, no tracking, no internet permission**.
- **No background services, no wake locks** — shooting stars pause when the screen is off or in background; optional reminders use lightweight one-shot `AlarmManager` alarms.
- **Safe to remove**: uninstalling returns your phone immediately to its previous launcher.
- **English (India)** UI, **portrait only**, **Android 8.0 (API 26)+** (`RenderEffect` blur on Android 12+ with graceful translucent fallback below).

---

## Features

### Version 1
- **Launcher core**: `MAIN + HOME + DEFAULT`, `singleTask`, `excludeFromRecents`, plus `LAUNCHER` entry for first-open setup.
- **Setup screen**: Opens Android's default home-app settings; button morphs into a loader and draws a checkmark once Kumkum Home is default.
- **Pink shooting-stars theme**: Deep-rose-to-soft-blush sky with static white stars and an occasional shooting star every `6–10s` (`~900ms`, paused below `Lifecycle.State.STARTED`).
- **Rolling clock & greeting**: Thin large time updated by `ACTION_TIME_TICK` (only changed digits roll over `250ms`), English (India) date/day, and time-of-day greeting for **Kumkum**.
- **iPhone-style home screen**: 4-column paged icon grid, sliding pill page dots, floating frosted glass dock (Phone, Messages, Camera, WhatsApp if installed).
- **App drawer**: Swipe up (`~300ms` spring, home scales to `0.96` and dims), glass search pill, 4-column alphabetical grid, Back returns home.
- **Concentric corners everywhere**: `inner radius = outer radius - padding - border width`.
- **Icon press micro-interaction**: Scales to `0.92` in `90ms`, springs back on release.

### Version 2
- **Icon packs (ADW / Nova)**: Parses `appfilter.xml` / `drawable.xml`, selectable in **Settings → Icon Packs** with `200ms` crossfade, DataStore persistence, original-icon fallback, and quiet fallback if a pack is uninstalled.
- **Single-icon customisation**: Long-press any icon (home, dock, or drawer) for a pink glass menu (**Change icon**, **Reset icon**, **Add / Remove from home**, **App info**, **Uninstall**). Searchable pack grid + **Choose from gallery** (zero-permission photo picker saved locally).
- **iPhone-style Edit Mode**: Long-press empty home area for gentle `~2°` alternating jiggle (`200ms` settle on exit), minus badges, drag-and-drop rearranging across pages (`~250ms` spring slide-aside), dock slot swapping, **Edit Wallpaper**, and **Edit Pages** (thumbnails with show/hide toggles).

### Version 3 (new)
- **Real Android widget hosting (`AppWidgetHost`)**: **Add Widget** in the edit-mode menu now opens a searchable pink glass **Widget Picker** grouped by app. Handles the widget binding permission flow (and optional configure activity) safely — denying shows a gentle message and never crashes. Widgets snap to the 4-column grid, resize by dragging the right/bottom edge handles in edit mode, and are removed with the minus badge.
- **Built-in To Do widget (Small & Wide)**: Pink glass card with concentric corners, `"To Do"` title with a heart. Tap `+` to add tasks, tap a task to tick it done (liquid heart fill rising from the bottom, single soft bounce, animated soft strikethrough, fades to `50%` and moves to the bottom), swipe left/right to delete. Empty state: `"Nothing here. Add your first task."` Saved locally in DataStore and also editable in **Settings → To Do**.
- **Important-Day reminders**: Manage upcoming days in **Settings → Important Days** (title, date, optional time, edit/delete). From **24 hours before** the day, a soft pink glass reminder card with a slow `~2s` pulsing rim light appears at the top of home (**`"Tomorrow: <title>"`**), switches to **`"Today: <title>"`** on the day itself, and disappears automatically at the end of the day. Overlapping days show the nearest one big and the next as a small line below. Optional notifications (24h before and morning of the day) use one-shot `AlarmManager` alarms; on Android 13+, `POST_NOTIFICATIONS` is requested politely only once.

> **Deferred to future versions**: Music minutes, big message, and study timer are intentionally not part of Version 3.

---

## Requirements

- JDK 17 or 21
- Android SDK (`compileSdk 35`, `build-tools 34.0.0` or `35.0.0`, `platform-tools` / `adb`)
- Gradle 8.8 (`./gradlew` is included)

---

## Build `app-release.apk`

1. Create a release keystore (first time only):
   ```bash
   keytool -genkeypair -v -keystore kumkum-release.jks -alias kumkum -keyalg RSA -keysize 2048 -validity 10000
   ```
   *(Keystores and `keystore.properties` are already gitignored.)*

2. Add `keystore.properties` in the project root:
   ```properties
   storeFile=kumkum-release.jks
   storePassword=YOUR_STORE_PASSWORD
   keyAlias=kumkum
   keyPassword=YOUR_KEY_PASSWORD
   ```

3. Build and test:
   ```bash
   ./gradlew testDebugUnitTest lintDebug assembleRelease
   ```
   Output: `app/build/outputs/apk/release/app-release.apk` *(without `keystore.properties`, Gradle outputs `app-release-unsigned.apk`; for quick local testing run `./gradlew assembleDebug`)*.

---

## Install, set as default, and remove safely

- **Install**: `adb install -r app/build/outputs/apk/release/app-release.apk` (or copy the APK to the phone and tap to install).
- **Set as default home**: Open **Kumkum Home** → tap **Set as default home app** → choose **Kumkum Home**.
- **Remove safely**: Open **Settings → Apps → Kumkum Home → Uninstall** (or switch back in **Default apps → Home app** first). Android immediately returns to the previous launcher.