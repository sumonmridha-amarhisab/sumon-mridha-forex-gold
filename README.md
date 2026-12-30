# BD Trade Pro — Forex Gold & Crypto Trade

Live XAU/USD (gold) price, TradingView chart, and indicator-based analysis
(RSI, MACD, EMA, liquidity, candles) — Screen 1: Forex Trade (Gold),
Screen 2: Forex / Binary Trade, with Analysis 1 & Analysis 2.
**v1.4.1** adds native Google sign-in in the Android apps (the phone's Gmail account chooser instead of the web login form). **v1.4.0** added Google sign-in, a **Dollar Sell** page (Binance/ePay/Meta rates
set live from the Admin panel, copyable account IDs, bKash/Nagad/Rocket/Upay/Bank
payment, WhatsApp + Messenger contact) and in-app chat with photo/screenshot
support. The owner manages users, messages, rates and forced app updates from a
separate Admin panel/app (never linked from the customer app).

**Live link (computer + phone browser):**
https://sumonmridha-amarhisab.github.io/sumon-mridha-forex-gold/

## বাংলা

এটা Sumon Mridha-র Forex Gold অ্যাপ। উপরের live link-এ ক্লিক করলেই কম্পিউটার
বা ফোনের ব্রাউজারে অ্যাপ চলবে — কিছু install করতে হবে না। চাইলে ব্রাউজারের
মেনু থেকে "Add to Home screen / Install app" করে ফোনে অ্যাপের মতো বসানো যায়।

### Android APK install করা
1. GitHub repo-র **Actions** ট্যাব থেকে সর্বশেষ "Build Android APK & AAB" run খুলুন।
2. নিচে **Artifacts** থেকে `BD-Trade-Pro-v1.4.1-apk` download করুন (zip-এর ভেতরে APK)।
3. ফোনে APK ফাইলটা খুলে install করুন। "Unknown apps" permission চাইলে allow করুন।
   (Play Store-এর বাইরে থেকে install করলে Android এই সতর্কতা দেখায় — এটা স্বাভাবিক।)

### ⚠️ ঝুঁকির সতর্কতা
এই অ্যাপ শুধু শিক্ষা ও তথ্যের জন্য। Signal ও % হলো indicator-ভিত্তিক সম্ভাবনার
হিসাব — লাভের কোনো গ্যারান্টি নেই। Forex/gold/binary/crypto ট্রেডিংয়ে বড়
loss-এর ঝুঁকি থাকে। আগে demo-তে যাচাই করুন, ছোট lot দিয়ে শুরু করুন।

## English

### How it works
- Static web app (`index.html`) hosted free on GitHub Pages — works on PC and phone.
- Live data: Binance XAUUSDT feed, api.gold-api.com, biquote.io, TradingView chart.
- Accounts/chat/rates: Google Firebase (free Spark plan) — Google sign-in,
  Firestore `users`, `chats/{uid}/messages`, `config/rates`, `config/appVersion`.
  Security rules are in [firestore.rules](firestore.rules) (admin = owner Gmail only).
  Paste the Firebase web config into the marked `FIREBASE_CONFIG` placeholder in
  both `index.html` and `admin.html` before deploying.
- Admin panel (`admin.html`, owner Gmail only — not linked from the customer app):
  user stats/list, client messages, rate/pair editor, forced-update publishing.
  Live at https://sumonmridha-amarhisab.github.io/sumon-mridha-forex-gold/admin.html
- Android customer app (`android/app`): WebView wrapper loading the live page
  (so Google sign-in/chat work; bundled copy is an offline fallback),
  package `com.sumonmridha.forexgold`, version 1.4.1 (141).
- Android admin app (`android-admin/`): same wrapper for the admin panel,
  package `com.sumonmridha.forexgold.admin`, version 1.0.1 (101), ADMIN-badge icon.
  Both are built by GitHub Actions as APK + AAB with the same release signing.

### Install the Android APK
Download the `BD-Trade-Pro-v1.4.1-apk` artifact from the latest
"Build Android APK & AAB" Actions run, unzip, and install the APK.
Allow "install unknown apps" if Android asks.

### Risk disclaimer
For education and information only — not financial advice. Signals are
indicator-based estimates with no guarantee of profit. Trading carries a
high risk of loss; test on demo first.

## Version history
- **v1.4.1** (2026-12-30) — Native Google sign-in in both Android apps:
  tapping "Connect with Google" now shows the phone's Gmail account list
  (Play Services account chooser) instead of the web email/password form;
  the ID token is handed to Firebase Auth in the WebView. Browser login
  unchanged. Customer versionCode 141; Admin 1.0.1 (101).
- **v1.4.0** (2026-12-30) — Dollar Sell update: Google sign-in + profile, Dollar
  Sell banner/page with live admin-set rates and copyable accounts, in-app chat
  with images, separate Admin panel + Admin app (users/messages/rates/forced
  update), new neon logo everywhere. Customer versionCode 140; Admin 1.0.0 (100).
- **v1.3.1** (2026-12-29) — Renamed to BD Trade Pro (versionCode 131).
- **v1.3.0** (2026-12-29) — Photo Logo + Instant Signal (Sumon's own photo logo, replacing the SM logo). GitHub Pages live link,
  installable PWA manifest/icons, Android WebView app
  (`com.sumonmridha.forexgold`, versionCode 130), privacy policy,
  Play Store-ready signing structure.
- **v1.2.0** — Photo Logo + Instant Signal (logo variant, not released).
- **v1.1.8** — Instant Signal + সঠিক W/L. SM logo version previously
  installed on the phone (old package `com.example.app`).
