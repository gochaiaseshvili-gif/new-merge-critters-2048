# New Merge Critters 2048 — Google Play Closed Testing & Legal Checklist

- **App Name:** New Merge Critters 2048
- **Package ID:** `com.iasegstudio.mergecritters2048`
- **Developer / Studio:** Iaseg Studio (`gocha.iaseshvili@gmail.com`)
- **Developer Website:** `https://gochaiaseshvili-gif.github.io/`
- **Privacy Policy URL:** `https://gochaiaseshvili-gif.github.io/privacy-policy.html`
- **app-ads.txt URL:** `https://gochaiaseshvili-gif.github.io/app-ads.txt`
- **AdMob Publisher Line:** `google.com, pub-2549275790934026, DIRECT, f08c47fec0942fa0`

## 1. Closed Testing AdMob Safety (`isTesting: true`)
`js/ads.js` is configured with **Official Google Test Ad Unit IDs** for Closed Testing:
- App ID: `ca-app-pub-3940256099942544~3347511713`
- Banner: `ca-app-pub-3940256099942544/6300978111`
- Interstitial: `ca-app-pub-3940256099942544/1033173712`
- Rewarded: `ca-app-pub-3940256099942544/5224354917`

Switch to your real AdMob IDs only when promoting to Production.

## 2. EU & US Privacy / Legal Compliance
- **In-App Links (Settings):** Both **Privacy Policy** and **Ad Privacy** (`AdsManager.showPrivacyOptions` -> Google UMP `showPrivacyOptionsForm`) are wired in `index.html` & `js/game.js`.
- **AdMob Console -> Privacy & messaging:**
  - Enable **European regulations (GDPR)** message.
  - Enable **US state regulations (CCPA/CPRA)** message.
- **AdMob `sellers.json`:** Set to **Transparent** (`Iaseg Studio`).
- **Google Payments / Tax (Georgia):** Submit **W-8BEN** with Foreign TIN (Georgia–US treaty).

## 3. Google Play Console Declarations
- **App Access:** All functionality available without login.
- **Ads:** Yes, my app contains ads.
- **Content Rating (IARC):** Everyone / PEGI 3 (no violence, no weapons, no gambling, no user-generated content).
- **Target Audience:** Ages 13+ / General Audience (do NOT select "Designed for Families / Children under 13" unless using child-directed ad treatment).
- **Data Safety Form:**
  - Collects data? **Yes** (Device or other IDs — Advertising ID, Approximate Location, App Interactions, Diagnostics via Google AdMob SDK).
  - Encrypted in transit? **Yes** (HTTPS).
  - Account deletion? **Not applicable** (no user accounts; game progress is stored locally in `localStorage`).

## 4. Android Build Checklist (when running Capacitor Android)
- `targetSdk = 36` (Android 15/16).
- `isMinifyEnabled = true`, `isShrinkResources = true`, `proguard-android-optimize.txt` in `release` buildType.
- `WindowInsetsCompat` (`systemBars() | displayCutout()`) padding so AdMob banners never overlap navigation bars or cutouts.
- `onTrimMemory(TRIM_MEMORY_UI_HIDDEN)` and clean `WebView` / `AdView` / `@JavascriptInterface` detachment in `onDestroy()`.
