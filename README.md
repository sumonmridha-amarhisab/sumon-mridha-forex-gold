# SUMON MRIDHA — Forex Gold & Crypto Trade

Live XAU/USD (gold) price, TradingView chart, and indicator-based analysis
(RSI, MACD, EMA, liquidity, candles) — Screen 1: Forex Trade (Gold),
Screen 2: Forex / Binary Trade, with Analysis 1 & Analysis 2.

**Live link (computer + phone browser):**
https://sumonmridha-amarhisab.github.io/sumon-mridha-forex-gold/

## বাংলা

এটা Sumon Mridha-র Forex Gold অ্যাপ। উপরের live link-এ ক্লিক করলেই কম্পিউটার
বা ফোনের ব্রাউজারে অ্যাপ চলবে — কিছু install করতে হবে না। চাইলে ব্রাউজারের
মেনু থেকে "Add to Home screen / Install app" করে ফোনে অ্যাপের মতো বসানো যায়।

### Android APK install করা
1. GitHub repo-র **Actions** ট্যাব থেকে সর্বশেষ "Build Android APK & AAB" run খুলুন।
2. নিচে **Artifacts** থেকে `SUMON-MRIDHA-v1.3.0-apk` download করুন (zip-এর ভেতরে APK)।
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
- No login, no personal data collected. See [privacy-policy.html](privacy-policy.html).
- Android app (`android/`): a lightweight WebView wrapper around the same web app,
  package `com.sumonmridha.forexgold`, built by GitHub Actions as APK + AAB
  (AAB is ready for a future Google Play Store release).

### Install the Android APK
Download the `SUMON-MRIDHA-v1.3.0-apk` artifact from the latest
"Build Android APK & AAB" Actions run, unzip, and install the APK.
Allow "install unknown apps" if Android asks.

### Risk disclaimer
For education and information only — not financial advice. Signals are
indicator-based estimates with no guarantee of profit. Trading carries a
high risk of loss; test on demo first.

## Version history
- **v1.3.0** (2026-12-29) — Photo Logo + Instant Signal (Sumon's own photo logo, replacing the SM logo). GitHub Pages live link,
  installable PWA manifest/icons, Android WebView app
  (`com.sumonmridha.forexgold`, versionCode 130), privacy policy,
  Play Store-ready signing structure.
- **v1.2.0** — Photo Logo + Instant Signal (logo variant, not released).
- **v1.1.8** — Instant Signal + সঠিক W/L. SM logo version previously
  installed on the phone (old package `com.example.app`).
