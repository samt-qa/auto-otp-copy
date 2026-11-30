<div align="center">

<img src="docs/assets/icon.svg" width="112" alt="OTP Copy icon" />

# OTP Copy · ناسخ الرمز

**Your verification code is on the clipboard the moment it arrives. Just paste.**<br/>
SMS · WhatsApp · Telegram · Email · RCS — offline, private, Arabic & English.

[![CI](https://github.com/samt-qa/auto-otp-copy/actions/workflows/ci.yml/badge.svg)](https://github.com/samt-qa/auto-otp-copy/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/samt-qa/auto-otp-copy?label=release&color=0F766E)](https://github.com/samt-qa/auto-otp-copy/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/samt-qa/auto-otp-copy/total?color=0F766E)](https://github.com/samt-qa/auto-otp-copy/releases)
[![Android 10+](https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white)](#install)
[![No internet permission](https://img.shields.io/badge/internet-none-16A34A)](#permissions)
[![License: Apache-2.0](https://img.shields.io/badge/license-Apache--2.0-blue)](LICENSE)

<a href="https://github.com/samt-qa/auto-otp-copy/releases/latest"><img src="https://img.shields.io/badge/Download%20APK-0F766E?style=for-the-badge&logo=android&logoColor=white" height="48" alt="Download APK" /></a>
&nbsp;
<a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/samt-qa/auto-otp-copy"><img src="https://img.shields.io/badge/Get%20it%20on%20Obtainium-5E35B1?style=for-the-badge" height="48" alt="Get it on Obtainium" /></a>

[English](#features) · [العربية](#العربية)

</div>

<p align="center">
  <img src="docs/screenshots/01-onboarding.png" width="200" alt="Welcome screen" />
  <img src="docs/screenshots/03-home.png" width="200" alt="Home screen with the last copied code" />
  <img src="docs/screenshots/06-home-ar-dark.png" width="200" alt="Arabic interface in dark mode" />
  <img src="docs/screenshots/04-settings.png" width="200" alt="Settings" />
</p>

## Features

| | |
|---|---|
| ⚡ **Instant** | An SMS with a code puts it on your clipboard in under a second, even with the app closed and the screen locked. |
| 💬 **SMS and apps** | SMS from any messaging app, plus notifications from WhatsApp, Telegram, Gmail, Outlook and RCS chats. |
| 🔒 **Private by design** | No `INTERNET` permission at all. Nothing leaves your phone. No analytics, no ads, no history. |
| 🧠 **Smart detection** | Ignores amounts (`QAR 250.00`), masked cards (`****4321`), phone numbers, dates and order numbers. Reads Arabic-Indic digits (`٤٨٢٩١٣`). |
| 🧹 **Clean clipboard** | Codes are marked sensitive (hidden in clipboard previews) and cleared after 30 s, 60 s or 2 min. |
| 🌍 **Arabic & English** | Full RTL support, light and dark themes, Material You colours. |

## Install

1. **Download** `auto-otp-copy-vX.Y.Z.apk` from the [latest release](https://github.com/samt-qa/auto-otp-copy/releases/latest).
   Or use **[Obtainium](https://github.com/ImranR98/Obtainium)** to install and get updates automatically from this repository.
2. Open the file and allow installing from this source when Android asks.
3. Open **OTP Copy** and follow the 3 setup steps. Done.

> **Why not Google Play?** Play does not allow SMS access for this kind of app. Releases here are signed by Samt Software; each one has a `.sha256` file you can check.

<details>
<summary><b>"The option is grey and can't be turned on"</b></summary>

Android 13+ protects SMS and notification access for apps installed from a file.
Open **App info → ⋮ (top corner) → Allow restricted settings**, then try again.
</details>

<details>
<summary><b>WhatsApp codes on Android 15+</b></summary>

Android 15+ hides OTP notification content from third-party apps. **SMS codes are not affected.**
To allow it, run once from a computer with ADB (the app shows this with a copy button under Settings → Fix WhatsApp notifications):

```
adb shell cmd appops set --user 0 com.samt.otp RECEIVE_SENSITIVE_NOTIFICATIONS allow
```

Realme / Oppo / OnePlus: if you get `does not have MANAGE_APP_OPS_MODES`, enable **Disable permission monitoring** in Developer options first.

<img src="docs/screenshots/05-fix.png" width="220" alt="Fix notifications screen" />
</details>

<details>
<summary><b>Codes stop being copied after a while</b></summary>

Some phones stop background apps. In the app open Settings → **Tips for your phone brand** (Samsung, Xiaomi, Oppo, Honor), or see [dontkillmyapp.com](https://dontkillmyapp.com).
</details>

## Permissions

| Permission | Why |
|---|---|
| `RECEIVE_SMS` | Read incoming SMS to find the code (never stored) |
| Notification access *(you grant it)* | Read codes from WhatsApp and other apps you allow |
| `POST_NOTIFICATIONS` | Short "Code copied ✓" confirmation, without the code |
| `VIBRATE` | Light haptic when a code is copied |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | Ask to keep the app awake so no code is missed |
| `WAKE_LOCK` | Used by AndroidX WorkManager to clear the clipboard on time |

**Never requested:** `INTERNET`, `READ_SMS`, Accessibility, `QUERY_ALL_PACKAGES`. CI fails the build if any of them appears. See the [privacy policy](PRIVACY.md).

## Build from source

Requirements: JDK 21 and the Android SDK (platform 37.2).

```
./gradlew testDebugUnitTest lintDebug assembleDebug
```

Kotlin · Jetpack Compose · Material 3 · DataStore · WorkManager. The detection engine is pure Kotlin with a table of real-world messages in [`OtpExtractorTest`](app/src/test/java/com/samt/otp/domain/OtpExtractorTest.kt).

- [Project specification](docs/OTP_Copy_Spec.md) · [Device testing](docs/TESTING.md) · [Releasing](docs/RELEASING.md)
- [Contributing](CONTRIBUTING.md) · [Security](SECURITY.md)

Found a message that wasn't detected? [Open an issue](https://github.com/samt-qa/auto-otp-copy/issues/new/choose) with the text (replace the real code with other digits).

## License

[Apache License 2.0](LICENSE) © Samt Software. Bundled fonts use the SIL Open Font License 1.1 ([NOTICE](NOTICE)).

---

<div dir="rtl">

## العربية

**رمز التحقق يصبح في الحافظة لحظة وصوله. الصقه مباشرة.**

<a href="https://github.com/samt-qa/auto-otp-copy/releases/latest"><b>⬇️ تحميل التطبيق (APK)</b></a>

### المميزات

- ⚡ **فوري:** رسالة فيها رمز ⇐ الرمز في الحافظة خلال أقل من ثانية، حتى والتطبيق مغلق والشاشة مقفلة.
- 💬 **SMS والتطبيقات:** رسائل SMS، وإشعارات واتساب وتيليجرام وGmail وOutlook ومحادثات RCS.
- 🔒 **خصوصية كاملة:** لا توجد صلاحية إنترنت إطلاقاً. لا شيء يخرج من جهازك. لا إحصاءات ولا إعلانات ولا سجل.
- 🧠 **اكتشاف ذكي:** يتجاهل المبالغ (250.00 ر.ق) وأرقام البطاقات المقنّعة والهواتف والتواريخ وأرقام الطلبات، ويفهم الأرقام العربية (٤٨٢٩١٣).
- 🧹 **حافظة نظيفة:** الرمز يُعلَّم كحساس ويُمسح تلقائياً بعد 30 ث أو 60 ث أو دقيقتين.
- 🌍 **عربي وإنجليزي:** دعم كامل للاتجاه من اليمين لليسار، ووضع فاتح وداكن.

### التثبيت

1. حمّل أحدث ملف `auto-otp-copy-vX.Y.Z.apk` من [صفحة الإصدارات](https://github.com/samt-qa/auto-otp-copy/releases/latest)، أو استخدم تطبيق **Obtainium** ليصلك كل تحديث تلقائياً.
2. افتح الملف واسمح بالتثبيت من هذا المصدر عندما يطلب أندرويد.
3. افتح **ناسخ الرمز** واتبع خطوات الإعداد الثلاث.

> **لماذا ليس في Google Play؟** المتجر لا يسمح بصلاحية SMS لهذا النوع من التطبيقات. الإصدارات هنا موقّعة من Samt Software، ومع كل إصدار ملف `.sha256` للتحقق.

**الخيار رمادي ولا يمكن تفعيله؟** افتح معلومات التطبيق ← ⋮ ← **السماح بالإعدادات المقيّدة**، ثم حاول مرة أخرى.

**رموز واتساب في أندرويد 15+:** النظام يخفي محتوى إشعارات الرموز، ورموز SMS لا تتأثر. للسماح بها نفّذ أمر ADB المذكور أعلاه مرة واحدة من الكمبيوتر، والشرح الكامل داخل التطبيق: الإعدادات ← إصلاح إشعارات واتساب.

**توقف النسخ بعد فترة؟** بعض الهواتف توقف التطبيقات في الخلفية. افتح الإعدادات ← تلميحات حسب نوع هاتفك.

صُنع بواسطة **Samt Software**.

</div>
