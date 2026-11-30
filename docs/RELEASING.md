# Releasing

Releases are APKs on GitHub Releases, signed with the Samt Software release key. There is no Google Play build (see spec §9).

## 1. Create the release key (once, ever)

The signing key identifies the app forever. Android refuses updates signed with a different key, and Google developer verification ties the package `com.samt.otp` to this key's certificate. **Never lose it and never replace it.**

```
keytool -genkeypair -v -keystore samt-otp-release.jks -alias samt-otp -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=Samt Software, O=Samt Software, C=QA"
```

- Store `samt-otp-release.jks` and both passwords in the company password manager, plus an offline backup.
- Never commit it. `.gitignore` already blocks `*.jks`, `*.keystore` and `keystore.properties`.
- Record the certificate fingerprint here after creating it:

```
keytool -list -v -keystore samt-otp-release.jks -alias samt-otp | grep SHA256
```

SHA-256 certificate fingerprint (created 2026-11-30):

```
CD:5B:AD:C9:11:5E:89:D2:5C:AD:99:54:CF:88:C3:94:28:35:E2:BD:28:96:1E:5B:01:6F:6C:38:83:5B:BB:8C
```

## 2. Configure GitHub secrets

In `samt-qa/auto-otp-copy` → Settings → Secrets and variables → Actions, add:

| Secret | Value |
|---|---|
| `OTP_KEYSTORE_BASE64` | `base64 -w0 samt-otp-release.jks` (PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("samt-otp-release.jks"))`) |
| `OTP_KEYSTORE_PASSWORD` | keystore password |
| `OTP_KEY_ALIAS` | `samt-otp` |
| `OTP_KEY_PASSWORD` | key password |

## 3. Local signed build (optional)

Keep the key in the project's `signing/` folder. The whole folder is ignored by git, so it is never pushed:

```
signing/samt-otp-release.jks
```

Then create `keystore.properties` in the project root (also ignored by git):

```
storeFile=signing/samt-otp-release.jks
storePassword=...
keyAlias=samt-otp
keyPassword=...
```

Then `./gradlew assembleRelease`.

## 4. Publish a version

1. Bump `versionCode` (+1) and `versionName` in `app/build.gradle.kts`.
2. Commit, then tag and push:

```
git tag v1.0.0
git push origin v1.0.0
```

3. The **Release** workflow runs tests, builds the signed APK, checks permissions and the signature, and publishes `auto-otp-copy-v1.0.0.apk` with its `.sha256`.

## 5. Google developer verification (before 2027)

From 2027 Android requires apps installed outside Play, on certified devices, to come from a verified developer. This is a Samt task, not a code task:

1. Create an organization account in the Android Developer Console and verify the company identity.
2. Register the package `com.samt.otp` with the release key's SHA-256 certificate fingerprint (step 1).
3. No Play listing is needed.
