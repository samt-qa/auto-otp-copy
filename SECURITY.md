# Security Policy

## Reporting a vulnerability

Please **do not open a public issue** for security problems.

Report privately through GitHub: **Security → Report a vulnerability** on
https://github.com/samt-qa/auto-otp-copy/security/advisories/new

Include the app version, Android version and device, and steps to reproduce. We aim to reply within 7 days.

## Scope

In scope: anything that could leak a code or message text (logs, storage, clipboard, exported components, intents), permission misuse, or a way to make the app copy attacker-chosen text.

## Verifying downloads

Every release APK is signed with the Samt Software release key and published with a `.sha256` file. Verify the certificate with:

```
apksigner verify --print-certs auto-otp-copy-vX.Y.Z.apk
```

The certificate fingerprint is listed in [docs/RELEASING.md](docs/RELEASING.md) once the key is created.
