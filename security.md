# Security (security.md)

Threat model for Kharcha — an **expense tracker that reads your SMS**. The
permissions are the product; the threat model is honest about what that
means, plus the local PIN/biometric and data-at-rest story.

## 1. Security stance (plain statement)

Kharcha reads incoming SMS to auto-parse bank transactions, stores
everything in a local Room database, and gates access with a PBKDF2-hashed
PIN + optional biometrics. There is **no INTERNET permission** — nothing
leaves the device. The sensitive surface is the SMS content itself.

## 2. Permission threat model

| Permission | Legit use | Risk if abused | Posture |
|---|---|---|---|
| READ_SMS | parse bank SMS | read all SMS content | Local-only processing; regexes extract amounts/merchants; full bodies are not persisted (only parsed fields — traced) |
| RECEIVE_SMS | broadcast trigger | same as above | Receiver gated by `BROADCAST_SMS` system permission |
| CAMERA | receipt OCR | photo capture | User-initiated scan flow only |
| USE_BIOMETRIC | unlock | n/a | Standard BiometricPrompt |

**Play-policy reality:** READ_SMS/RECEIVE_SMS are restricted to default
SMS handlers on Google Play — sideload distribution is the current model
([spec-delivery.md](spec-delivery.md) §4, [roadmap.md](roadmap.md) §3.1).

## 3. Local data protection

| Control | Detail | Gap (documented) |
|---|---|---|
| PIN hashing | PBKDF2WithHmacSHA256, 10k iterations, 256-bit, 16-byte salt (tested) | 10k iterations is light for 2026 — uplift or KeyStore-backed secret ([roadmap.md](roadmap.md) §3.2) |
| Verify | re-derive + compare | plain `String.equals` — not constant-time; low risk for a local PIN, noted |
| Biometric | BiometricPrompt unlock | fallback to PIN |
| Rate limiting | none on wrong-PIN attempts | gap — local-only exposure; candidate polish |
| DB at rest | unencrypted Room | `allowBackup=true` + backup rules — review which data enters cloud backups ([spec-data.md](spec-data.md) §8); SQLCipher is the candidate if threat model demands |
| Widgets | balance visible on lock screen potentially | user-tunable via widget settings |

## 4. No-network guarantee (verified)

The manifest declares **no INTERNET permission** — the OS-level guarantee
that no data can leave the device, regardless of code behavior. ML Kit/TF
Lite run on-device; `secrets.template` documents optional cloud keys as
unused without configuration.

## 5. Supply chain

Room/Hilt/CameraX/ML Kit from Google Maven; POI/OpenCSV/Vico from Maven +
JitPack; TF Lite from Maven. Dependabot absent (roadmap adds it with CI).
The committed `.kotlin` error log contained an author machine path —
removal planned ([roadmap.md](roadmap.md) §1.2).

## 6. Reporting

Personal educational project — no bounty/SLA. Open an issue at
https://github.com/Arvind826688/Kharcha/issues. No pre-existing SECURITY.md
in this repo — this file is the security doc of record.