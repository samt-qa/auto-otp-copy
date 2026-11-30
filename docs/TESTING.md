# Device testing

Automated: `./gradlew testDebugUnitTest` runs the extractor table (37 real-world messages), normalizer, pipeline de-duplication and redaction tests. This file records **manual** results on real phones (spec §8 and §8.5).

Replace real codes with other digits before pasting any message here.

## Checklist per device

| # | Check | Expected |
|---|---|---|
| 1 | SMS with a code from a normal number, app closed, screen locked | Code in clipboard < 1 s, "Code copied ✓" notification |
| 2 | SMS from a service / short-code sender (bank, Google) | Same as 1 |
| 3 | Long multipart SMS with a code | Copied once |
| 4 | Same code by SMS and by notification | Copied once |
| 5 | Bank SMS with amount and masked card | Only the code is copied |
| 6 | WhatsApp business code | Copied, or home shows "WhatsApp codes are hidden" |
| 7 | After ADB `RECEIVE_SENSITIVE_NOTIFICATIONS allow` | Fix screen shows ✅ and WhatsApp codes copy |
| 8 | Clipboard auto-clear at 60 s | Cleared |
| 9 | Copy something else within 60 s (app in background) | See known limitation below |
| 10 | Arabic + dark, English + light, font size 130% | Layout correct, code shown LTR |
| 11 | `adb logcat \| grep -i otpcopy` during 1–6 | No code digits in any line |
| 12 | Reboot, then SMS with a code | Copied (receiver survives reboot) |

## Results

| Device | Android / UI | Date | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 10 | 11 | 12 | Notes |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Samsung Galaxy S26 | One UI ? / Android ? | | | | | | | | | | | | | Primary device. Record Android 15 redaction behaviour here. |
| Pixel | Android 16+ | | | | | | | | | | | | | |
| Xiaomi / Redmi | HyperOS | | | | | | | | | | | | | Check service-number SMS (otphelper #197) |
| Oppo / Realme | ColorOS | | | | | | | | | | | | | Check ADB `MANAGE_APP_OPS_MODES` note (otphelper #229) |
| Old device | Android 10 | | | | | | | | | | | | | minSdk check |

## Known limitations

- **Clipboard clear vs. user copy (check 9):** Android 10+ hides the clipboard from background apps, so the app cannot know whether you copied something else after the code. If the app is in the foreground it checks and keeps your text; in the background it clears after the delay. The settings screen states this. Choose "Off" to never clear.
- **Alphanumeric codes** (e.g. `GW7C`) are only detected right after a keyword like "code:".
- **Android 15+ notifications** need the ADB command for WhatsApp and other apps; SMS is unaffected.
