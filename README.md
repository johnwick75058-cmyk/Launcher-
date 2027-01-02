# Kumkum Home — Version 8

A light, fast, private, and safe personal Android home-screen launcher built with Kotlin and Jetpack Compose for **Samsung Galaxy A33** (6.4 inch, `1080×2400`, `90Hz`).

- **No ads, no tracking, no background polling, no wake locks, no constant background services.**
- **Classic iOS 18 style (NOT Liquid Glass)**: built strictly around [DESIGN.md](DESIGN.md) (`#7A1E42` deep rose → `#F9D3E0` blush gradient sky, flat translucent white-pink surfaces ~25% white with thin hairline borders and soft shadows, `#E91E63` heart-pink accent ~10% max, `50dp`/`25dp` iOS pill buttons, no heavy blur, no rim lights, no refraction).
- **Privacy first**: Music Minutes, Study Timer, custom wallpapers, and App Library launch suggestions stay entirely on the phone. Big Message lock-screen notifications show only `"A message from Vansh"` — never message text.
- **Safe to remove**: Uninstalling returns your phone immediately to its previous launcher.
- **English (India)** UI, **portrait only**, **Android 8.0 (API 26)+**.

---

## Features (Versions 1–8)

### Version 1 — Launcher Core & Pink Shooting-Stars Sky
- Real Android launcher (`MAIN + HOME + DEFAULT`, `singleTask`, `excludeFromRecents`).
- Friendly first-open setup screen with morphing loader → checkmark button (`360ms`).
- Pink gradient sky with subtle stars and occasional shooting stars (`6–10s` interval, `900ms` streak, paused automatically when backgrounded or screen off).
- Large thin rolling clock (`ACTION_TIME_TICK`, `250ms` per-digit roll), English (India) date/day, time-of-day greeting for **Kumkum**.
- iPhone-style 4-column paged icon grid, page dots, 4-slot floating dock (Phone, Messages, Camera, WhatsApp if installed).
- Press micro-interaction: icon scales to `0.92` in `90ms` with spring back.

### Version 2 — Icon Packs, Custom Icons & Edit Mode
- Standard ADW/Nova icon packs (`appfilter.xml` / `drawable.xml`) with `200ms` crossfade, DataStore persistence, original-icon fallback, and quiet fallback if a pack is uninstalled.
- Long-press menu on any icon (**Change icon**, **Reset icon**, **Add to Home Screen / Remove from home**, **App info**, **Uninstall**).
- Searchable icon-pack picker plus **Choose from gallery** (zero-permission Android Photo Picker cropped locally to a rounded square).
- iPhone-style Edit Mode (long-press empty home area): gentle alternating jiggle, minus badges, drag-and-drop rearranging across pages, dock slot swapping, **Edit Wallpaper**, and **Edit Pages**.

### Version 3 — Widgets, Built-in To Do & Important Days
- Real Android widget hosting (`AppWidgetHost`) with searchable grouped **Widget Picker**, safe bind/configure flow, minus badge removal, and grid-snapped right/bottom resize handles.
- Built-in translucent **To Do** widget with quick-add dialog, liquid rising heart fill, single soft bounce, animated strikethrough, done items faded to `50%` and sorted to the bottom, swipe-to-delete, and **Settings → To Do**.
- **Important Days** in **Settings → Important Days**: upcoming reminders appear at the top of home `24 hours` before (`"Tomorrow: <title>"`), switch to `"Today: <title>"` on the day, disappear at end of day, with optional one-shot `AlarmManager` alerts.

### Version 4 — Music Minutes & Big Message from Vansh
- **Music Minutes**: event-driven `NotificationListenerService` + `MediaSessionManager` counting strictly while music is actually playing (`PlaybackState.STATE_PLAYING`) across Spotify, YouTube Music, and other music apps. Pill under the clock rolls changed digits (`250ms`); tap opens today's breakdown and last 7 days totals. Midnight reset, stored locally only.
- **Big Message from Vansh**: large `34sp` card at the top of home with spring entrance (`0.96 → 1.0`, `300ms`), heart + `"From Vansh"` label. Auto fades out after `5–10` minutes, swipe to dismiss early, tap to open **Hamara Khat** (`com.vansh.hamara_khat`) if installed. Strictly verifies sender UID and shows only `"A message from Vansh"` on lock screen. Includes **Settings → From Vansh → Send test message** when Firebase is not yet configured.

### Version 5 — Study Timer, `DESIGN.md` & Final Polish
- **Study pill** beside the Music pill under the clock: tap to start a calm **25-minute** focus session with rolling countdown ring.
- During the session, app icons, widgets, and dock softly fade to **`35%` opacity** (`400ms`) and icons slightly desaturate; shooting stars slow down (`18–26s` interval) and dim so they do not pull attention.
- Tapping any faded icon, widget, or App Library app shows `"Study time — 18 min left"` and blocks launching the app.
- Long-press and hold the Study pill continuously for **1 second** to end early (releasing early cancels smoothly); whole completed minutes are credited.
- When 25 minutes complete: soft synthesized two-note chime, liquid rising heart fill with one soft bounce, `"Well done, Kumkum"` celebration card with today's study total, and icons fade back in (`400ms`).
- Today's total and last 7 days breakdown saved locally in DataStore and shown in **Settings → Study**.
- Active sessions survive screen off and phone restart via one-shot `AlarmManager.setAndAllowWhileIdle` and `RECEIVE_BOOT_COMPLETED` rescheduling (zero polling or wake locks).

### Version 6 — iPhone Paging, App Library & 60fps Polish
- Horizontal paging only with exact screen-fit 4-column grid calculated above the reserved dock.
- App Library auto-categorises apps into `Suggestions`, `Recently Added`, `Social`, `Utilities`, `Productivity & Finance`, `Photo & Video`, `Music`, `Study`, `Shopping`, `Games`, and `Other`, hiding empty sections.
- Pre-warmed `36 MB` icon cache (zero decode during paging), cached category computation, uniform squircle tiles everywhere including dock, and `52dp` context menu rows.

### Version 7 — Classic iOS 18 Style, 6 Built-in Live Wallpapers & Motion Polish
- Classic iOS 18 flat translucent style (no blur, no rim light, no refraction), smart dock hide (`250ms` ease-out), swipe-up search removed, anchored long-press menu (`0.9 → 1.0`, `220ms` ease-out), lifted icon (`1.08×`), `1.2°` Edit Mode jiggle, app open/close zoom (`300ms`/`280ms` ease-out), category folder stagger (`20ms`), and **6 built-in minimal pink live wallpapers** (`Blush Gradient` default, `Rose Petals`, `Shooting Stars`, `Pink Clouds`, `Heart Bubbles`, `Minimal Lines`) + static **Gallery photo**.

### Version 8 — Complete Galaxy A33 Spec Pass (`90Hz`, `Add Apps`, Full-Screen App Library, 4 Scrollable To-Do Sizes)
- **90Hz refresh rate preference**: politely requests the display's `90Hz` mode at native resolution (`1080×2400` on Samsung Galaxy A33).
- **iOS pill buttons (`50dp`, `25dp` radius)** restored across primary/secondary buttons and App Library / Add Apps / Widget search pills.
- **Curated first-run home screen**: `Phone`, `Messages`, `Camera`, `WhatsApp` in the dock and `Instagram`, `YouTube`, `Spotify`, `Gallery` on page 0; remaining installed apps sit cleanly in App Library until added.
- **Add Apps picker**: Edit Mode menu now includes **Add Apps**, **Add Widget**, **Customise**, **Edit Wallpaper**, **Edit Pages**, and **Done**. Tap any app in the searchable picker (or long-press in App Library → **Add to Home Screen**) to add directly to the current home page.
- **True full-screen App Library**: `HorizontalPager` fills the entire screen and `PageIndicator` + dock float over home pages only — App Library scrolls vertically all the way down past every folder label (including the last row) with no invisible dock gap. Back exits via reverse paging. **`Suggestions`** always fills up to **`3` large + `2×2` mini (`7` apps)**.
- **Soft swipe-up bounce**: pulling up on home gives a gentle rubber-band bounce back with zero search overlay.
- **Upgraded To-Do widget (all 4 sizes)**: Small **`2×2`**, Medium **`4×2`**, Large **`4×4`**, and Extra Large **`4×5`**, resizable on the grid. Task list scrolls vertically **inside** the widget with a soft bottom-edge fade (no `"see more"` cut-off), drag-handle reordering for active tasks, swipe-to-delete, liquid heart tick + single bounce + strikethrough, and date + remaining count on Large / Extra Large sizes.

---

## Build `app-release.apk`

1. **Create a release keystore** (first time only):
   ```bash
   keytool -genkeypair -v -keystore kumkum-release.jks -alias kumkum -keyalg RSA -keysize 2048 -validity 10000
   ```
2. **Create `keystore.properties`** in the project root *(gitignored — never commit secrets)*:
   ```properties
   storeFile=kumkum-release.jks
   storePassword=YOUR_STORE_PASSWORD
   keyAlias=kumkum
   keyPassword=YOUR_KEY_PASSWORD
   ```
   *(You can also pass `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` as environment variables.)*
3. **Run unit tests, lint, and build the release APK**:
   ```bash
   ./gradlew testDebugUnitTest lintDebug assembleRelease
   ```
   - Signed output: `app/build/outputs/apk/release/app-release.apk`
   - Without `keystore.properties`: `app/build/outputs/apk/release/app-release-unsigned.apk`
   - Quick local debug build: `./gradlew assembleDebug`

*(Note: Optional Firebase setup for Big Message from Vansh — see below.)*

---

## Optional Firebase Setup (Big Message from Vansh)

Kumkum Home uses the **same Firebase project as Hamara Khat** (`com.vansh.hamara_khat`) for FCM data-only messages.

1. In the Firebase Console for your **Hamara Khat** project, add an Android app with package name **`com.kumkum.home`**.
2. Download **`google-services.json`** and place it in the project root (`Launcher-/google-services.json` — already gitignored).
3. Rebuild `./gradlew assembleRelease`. Gradle automatically detects `google-services.json`, enables `com.google.gms.google-services`, bundles `firebase-messaging`, registers `VanshMessagingService`, and flips `BuildConfig.FIREBASE_CONFIGURED` to `true`. Without it, **zero** `INTERNET` or `WAKE_LOCK` permissions are included in the APK.
4. On Kumkum's phone, open **Settings → From Vansh**, paste **Vansh's Firebase UID**, and tap **Save account**.
5. Send an **FCM data-only message** (never include a `notification` payload, so Android never leaks message text on the lock screen):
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
   - `minutes` (optional): display duration clamped to `5–10` (defaults to `10`).

---

## Install & Set as Default Home

1. **Install via USB (ADB)**:
   ```bash
   adb install -r app/build/outputs/apk/release/app-release.apk
   ```
   *(Or copy the APK to the phone, tap it, and allow installing from that file manager when prompted.)*
2. **Set as default home app**:
   - Open **Kumkum Home** → tap **Set as default home app** → choose **Kumkum Home**.
   - On some phones you can also switch anytime under **Settings → Apps → Default apps → Home app**.

---

## Permissions Explained (in simple English)

Kumkum Home asks for only what it needs — **no internet permission** (unless you explicitly add Firebase `google-services.json`), **no location**, **no contacts**, **no storage**, and **no microphone**.

- **Notification access** *(optional, for Music Minutes)*:
  Used **only** to check whether a music app (Spotify, YouTube Music, etc.) is currently playing so Kumkum Home can count your minutes today. **No notification text, chats, or personal messages are ever read, stored, or sent anywhere.**
  Enable via **Settings → Music Minutes → Open notification access → Kumkum Home Music Minutes**.
- **Notifications** *(optional, Android 13+)*:
  Asked politely **once** when you add an Important Day reminder. Used for gentle alerts 24 hours before and on the morning of an Important Day, when a 25-minute Study session finishes, and for private `"A message from Vansh"` alerts (never showing message text on the lock screen).
- **Run at startup (`RECEIVE_BOOT_COMPLETED`)**:
  Used silently with no UI prompt to re-register your one-shot Important Day reminders and finish/restore an active Study Timer after a phone restart.

---

## How to Remove Safely & Go Back to Your Old Launcher

Kumkum Home never modifies system settings or deletes data from other apps.

1. *(Optional)* Switch back first: **Settings → Apps → Default apps → Home app** → pick your previous launcher (for example One UI Home, Pixel Launcher, or System Launcher).
2. Uninstall: **Settings → Apps → Kumkum Home → Uninstall** *(or run `adb uninstall com.kumkum.home`)*.
3. Android immediately returns to your previous launcher with all your apps and wallpapers untouched.