# कुमकुम होम (Kumkum Home) — Version 1

एक हल्का, तेज़, निजी और सुरक्षित Android होम-स्क्रीन लॉन्चर — Kotlin और Jetpack Compose में बनाया गया।

- **कोई विज्ञापन नहीं**, **कोई ट्रैकिंग नहीं**, **कोई इंटरनेट अनुमति नहीं** (`0` permissions)।
- **कोई बैकग्राउंड सर्विस नहीं**, **कोई wake lock नहीं** — मिड-रेंज फ़ोन पर स्मूद और बैटरी के लिए हल्का।
- **पूरी तरह सुरक्षित**: अनइंस्टॉल करते ही फ़ोन अपने पुराने लॉन्चर पर लौट जाता है।
- **Android 8.0 (API 26)+**, केवल पोर्ट्रेट मोड, Android 12+ पर असली `RenderEffect` ग्लास ब्लर और पुराने वर्ज़न पर ट्रांसलूसेंट पिंक-व्हाइट ग्लास फ़ॉलबैक।

---

## Version 1 में क्या है

- **लॉन्चर कोर**: `MAIN + HOME + DEFAULT`, `singleTask`, `excludeFromRecents`।
- **हिंदी सेटअप स्क्रीन**: पहली बार खोलने पर डिफ़ॉल्ट होम सेटिंग्स खोलने का बटन; डिफ़ॉल्ट बनने पर बटन लोडर में बदलकर चेकमार्क ड्रॉ करता है।
- **पिंक शूटिंग-स्टार्स थीम**: गहरे रोज़ से सॉफ़्ट ब्लश ग्रेडिएंट आसमान, स्थिर सफेद तारे, और हर 6–10 सेकंड में ~900ms का शूटिंग स्टार (बैकग्राउंड में या स्क्रीन बंद होने पर पॉज़ हो जाता है)।
- **घड़ी व अभिवादन**: ऊपर पतले अक्षरों में बड़ा समय, नीचे हिंदी में दिन व तारीख, और समय के अनुसार अभिवादन (`सुप्रभात` / `शुभ दोपहर` / `शुभ संध्या` / `शुभ रात्रि`) — **कुमकुम** नाम के साथ।
- **iPhone-स्टाइल होम स्क्रीन**: 4-कॉलम आइकन ग्रिड, स्लाइडिंग पिल पेज डॉट्स, और नीचे फ़्लोटिंग ग्लास डॉक (Phone, Messages, Camera, और अगर इंस्टॉल हो तो WhatsApp)।
- **Concentric Corners नियम**: डॉक, आइकन टाइल्स, सेटअप कार्ड, ऐप ड्रॉअर और सर्च पिल — हर जगह `inner = outer - padding - border`।
- **बेसिक ऐप ड्रॉअर**: ऊपर स्वाइप करें (~300ms स्प्रिंग), होम 0.96 पर स्केल व हल्का डिम होता है, ऊपर ग्लास सर्च पिल (तुरंत फ़िल्टर), 4-कॉलम वर्णमाला ग्रिड, और Back दबाने पर होम पर वापसी।
- **Micro-interactions**:
  - Icon press: `90ms` में `0.92` स्केल, रिलीज़ पर स्प्रिंग बैक।
  - Clock minute change: केवल बदला हुआ अंक `250ms` में रोल।
  - Setup success button: खुद का लोडर बनकर फिर चेकमार्क ड्रॉ करता है।
  - Page swipe: उँगली के साथ मूवमेंट, ~`300ms` स्प्रिंग सेटल, स्लाइडिंग पिल पेज डॉट्स।

> **Version 1 सीमा**: इसमें अभी icon packs, widgets, to-do, reminders, music minutes, या study timer शामिल नहीं हैं — वे बाद के वर्ज़न के लिए रखे गए हैं।

---

## आवश्यकताएँ

- JDK 17 या 21
- Android SDK (`compileSdk 35`, `build-tools 34.0.0` या `35.0.0`, `platform-tools` / `adb`)
- Gradle 8.8 (रिपॉज़िटरी में `./gradlew` शामिल है)

---

## `app-release.apk` कैसे बनाएँ (Build Release APK)

### 1. रिलीज़ कीस्टोर बनाएँ (पहली बार केवल एक बार)

```bash
keytool -genkeypair -v \
  -keystore kumkum-release.jks \
  -alias kumkum \
  -keyalg RSA -keysize 2048 \
  -validity 10000
```

> `*.jks`, `*.keystore`, और `keystore.properties` पहले से `.gitignore` में हैं — इन्हें कभी Git में कमिट न करें।

### 2. प्रोजेक्ट रूट में `keystore.properties` बनाएँ

```properties
storeFile=kumkum-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=kumkum
keyPassword=YOUR_KEY_PASSWORD
```

### 3. Signed Release APK बिल्ड करें

```bash
./gradlew assembleRelease
```

बिल्ड पूरा होने के बाद APK यहाँ मिलेगा:

```text
app/build/outputs/apk/release/app-release.apk
```

*(अगर `keystore.properties` नहीं है, तो Gradle `app-release-unsigned.apk` बनाता है — जिसे सीधे फ़ोन पर इंस्टॉल करने से पहले `apksigner` से साइन करना होगा। त्वरित व्यक्तिगत टेस्टिंग के लिए `./gradlew assembleDebug` से `app/build/outputs/apk/debug/app-debug.apk` भी बनाया जा सकता है।)*

### यूनिट टेस्ट और Lint चलाएँ

```bash
./gradlew testDebugUnitTest lintDebug
```

---

## फ़ोन पर कैसे इंस्टॉल करें

### विकल्प A: USB (`adb`) से

फ़ोन में **Developer Options → USB Debugging** चालू करें और चलाएँ:

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

### विकल्प B: सीधे फ़ोन पर कॉपी करके

1. `app-release.apk` को फ़ोन में भेजें (USB, ड्राइव, या लोकल शेयर)।
2. फ़ाइल पर टैप करें और ज़रूरत हो तो **Install unknown apps** की अनुमति देकर इंस्टॉल करें।

---

## डिफ़ॉल्ट होम ऐप (Default Home) कैसे सेट करें

1. इंस्टॉल के बाद **कुमकुम होम** ऐप खोलें।
2. हिंदी सेटअप स्क्रीन पर **“डिफ़ॉल्ट होम ऐप सेट करें”** बटन दबाएँ।
3. Android की **Default home app** सेटिंग्स में **कुमकुम होम** चुनें।
4. वापस आने पर बटन अपने-आप लोडर में बदलकर चेकमार्क दिखाएगा और होम स्क्रीन खुल जाएगी।

*(आप चाहें तो कभी भी Android **Settings → Apps → Default apps → Home app** से इसे बदल सकते हैं।)*

---

## सुरक्षित रूप से कैसे हटाएँ (Safe Removal)

1. Android **Settings → Apps → कुमकुम होम** खोलें और **Uninstall** दबाएँ (या पहले **Settings → Apps → Default apps → Home app** में पुराना लॉन्चर चुनकर फिर अनइंस्टॉल करें)।
2. **कुमकुम होम** हटते ही आपका फ़ोन तुरंत अपने पिछले लॉन्चर पर वापस चला जाएगा — कोई डेटा या सेटिंग खराब नहीं होती।