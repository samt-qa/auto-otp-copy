# Contributing

Thanks for helping! Bug reports with real (code-masked) message examples are the most valuable contribution.

## Ground rules

- **No internet permission, ever.** PRs that add `INTERNET`, `READ_SMS`, Accessibility or `QUERY_ALL_PACKAGES` will be closed. CI checks this.
- **Never log a code or message text**, not even in debug builds. Log events only (`OTP detected, len=6, source=SMS`).
- **Do not copy code from GPL/AGPL projects** (for example other OTP helpers). This project is Apache-2.0 and must stay compatible. Write your own implementation.
- All user-facing text lives in `values/strings.xml` and `values-ar/strings.xml`. Add both languages.
- Use `start`/`end`, never `left`/`right`. Codes are always shown left-to-right.

## Detection changes

`OtpExtractor` is the heart of the app. Any change to it must come with new rows in `OtpExtractorTest` showing the message that failed before and passes now. Replace real codes with other digits before sharing a message.

## Checks

```
./gradlew testDebugUnitTest lintDebug assembleDebug
ktlint "app/src/**/*.kt" "*.kts" "app/*.kts"
```

Add `// SPDX-License-Identifier: Apache-2.0` at the top of new Kotlin files.

By contributing you agree your contribution is licensed under the Apache License 2.0.
