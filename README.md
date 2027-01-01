# Kumkum Home — Version 4

A light, fast, private, and safe Android home-screen launcher built with Kotlin and Jetpack Compose.

- **No ads, no tracking, no background polling, no wake locks**.
- **Privacy first**: Music Minutes stays entirely on the phone (no notification text is ever read or sent). Big Message lock-screen notifications show only `"A message from Vansh"` — never the message text.
- **Safe to remove**: Uninstalling returns your phone immediately to its previous launcher.
- **English (India)** UI, **portrait only**, **Android 8.0 (API 26)+** (`RenderEffect` blur on Android 12+ with translucent fallback below).

---

## Features

### Version 1
- Real launcher (`MAIN + HOME + DEFAULT`, `singleTask`, `excludeFromRecents`), first-open setup screen with morphing loader → checkmark button.
- Pink shooting-stars theme (`6–10s` interval, `~900ms`, paused when backgrounded or screen off).
- Large thin rolling clock (`ACTION_TIME_TICK`, `250ms` per-digit roll), English (India) date/day, greeting for **Kumkum**.
- iPhone-style 4-column paged icon grid, sliding pill page dots, 4-slot floating frosted glass dock (Phone, Messages, Camera, WhatsApp if installed).
- Swipe-up App Drawer (`~300ms` spring, home scales to `0.96` and dims), glass search pill, alphabetical 4-column grid, Back returns home.
- Concentric corners everywhere (`inner radius = outer radius - padding - border`), icon press scale to `0.92` in `90ms` + spring back.

### Version 2
- ADW/Nova icon packs (`appfilter.xml` / `drawable.xml`) with `200ms` crossfade, DataStore persistence, original-icon fallback, quiet fallback on uninstall.
- Long-press icon menu (**Change icon**, **Reset icon**, **Add / Remove from home**, **App info**, **Uninstall**), searchable pack icon picker + **Choose from gallery** (zero-permission photo picker stored locally).
- Edit Mode: long-press empty home area for gentle `~2°` alternating jiggle (`200ms` settle), minus badges, drag-and-drop rearranging across pages (`~250ms` spring), dock slot swapping, **Edit Wallpaper**, **Edit Pages**.

### Version 3
- Real Android widget hosting (`AppWidgetHost`) with searchable grouped **Widget Picker**, safe bind/configure flow, minus badge removal, and grid-snapped right/bottom edge resize handles.
- Built-in pink glass **To Do** widget (Small `2 × 2` & Wide `4 × 2`) with quick-add editor, liquid rising heart fill, single bounce, soft strikethrough, done fade to `50%` sorted to bottom, swipe-to-delete, and **Settings → To Do**.
- **Important Days** in **Settings → Important Days**: upcoming reminders appear at top of home `24 hours` before (`"Tomorrow: <title>"`, slow `~2s` pulsing rim light), switch to `"Today: <title>"` on the day, disappear at end of day, optional one-shot `AlarmManager` alerts with polite one-time `POST_NOTIFICATIONS` request.

### Version 4 (new)
- **Music Minutes**:
  - Event-driven `NotificationListenerService` + `MediaSessionManager` counting strictly while `PlaybackState.STATE_PLAYING` (Spotify, YouTube Music, and any other music app). Zero polling, zero wake locks, nothing read or transmitted.
  - Small pink glass pill under the clock: music note icon + `"Music today: 47 min"` with `250ms` rolling digits (only changed digits roll). Shows `"Tap to set up music minutes"` until notification access is granted.
  - Tap opens a concentric pink glass detail card showing **Spotify**, **YouTube Music**, **Other apps**, and **Last 7 days** totals. Daily total resets at midnight and keeps the last 7 days locally.
  - Setup & plain-English privacy explanation in **Settings → Music Minutes** with button opening Android notification-access settings.
- **Big Message from Vansh**:
  - Large `34sp` soft pink glass card at the top of home with gentle spring entrance (`scale 0.96 → 1.0`, `~300ms`), heart + `"From Vansh"` label.
  - Auto fades out after `5–10 minutes` (default `10`), swipe horizontally to dismiss early, tap to open **Hamara Khat** (`com.vansh.hamara_khat`) if installed.
  - New message replaces any currently shown card and restarts the timer.
  - Only messages whose sender matches **Vansh's account ID / UID** are accepted; everything else is ignored.
  - Lock-screen notification never reveals message content — only **`"A message from Vansh"`**.
  - Without Firebase configured, **Settings → From Vansh → Send test message** previews the big card locally.

> **Deferred to future versions**: Study timer is intentionally not part of Version 4.

---

## Firebase Setup (for Big Message from Vansh)

Kumkum Home uses the **same Firebase project as Hamara Khat** (`com.vansh.hamara_khat`) for FCM data messages.

1. In the Firebase Console for your **Hamara Khat** project, add an Android app with package name **`com.kumkum.home`**.
2. Download **`google-services.json`** and place it in the **project root** (`Launcher-/google-services.json`). *(It is already in `.gitignore` so secrets stay local.)*
3. Rebuild `./gradlew assembleRelease`. Gradle automatically detects `google-services.json`, enables the `google-services` plugin, bundles `firebase-messaging`, registers `VanshMessagingService`, and flips `BuildConfig.FIREBASE_CONFIGURED` to `true`.
4. On Kumkum's phone, open **Settings → From Vansh**, paste **Vansh's Firebase UID**, and tap **Save account**.
5. Send an **FCM data-only message** (do not include a `notification` block, so Android never leaks content onto the lock screen!) with these fields:
   ```json
   {
     "data": {
       "sender_uid": "<VANSH_FIREBASE_UID>",
       "text": "Miss you, Kumkum!",
       "minutes": "10"
     }
   }
   ```
   - `text` (required): message shown big on home.
   - `sender_uid` (required; also accepts `sender` or `from_uid`): must match the saved Vansh UID.
   - `minutes` (optional): display duration, clamped to `5–10` (defaults to `10`).

---

## Build `app-release.apk`

1. Create a release keystore (first time only):
   ```bash
   keytool -genkeypair -v -keystore kumkum-release.jks -alias kumkum -keyalg RSA -keysize 2048 -validity 10000
   ```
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
- **Music minutes access**: Open **Settings → Music Minutes** → **Open notification access** → toggle **Kumkum Home Music Minutes** on.
- **Remove safely**: Open **Settings → Apps → Kumkum Home → Uninstall** (or switch back in **Default apps → Home app** first). Android immediately returns to the previous launcher.