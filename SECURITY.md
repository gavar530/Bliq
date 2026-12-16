# Security Policy

Bliq works fully offline and stores data only on the device.

## Reporting a vulnerability
Please do **not** open a public issue for security problems. Use GitHub's "Report a vulnerability" (Security tab) on this repository, or contact the maintainer privately. You will get a reply as soon as possible.

## What is protected
- History and last text: AES-256-GCM with a key in the Android Keystore (never leaves the device).
- Backup files: optional passphrase, PBKDF2-HMAC-SHA256 (65,536 iterations) + AES-256-GCM.

## Never commit
`*.jks`, `*.keystore`, `keystore.properties`, passphrases, or Play Console credentials.
