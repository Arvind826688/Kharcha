# Privacy Policy

**Effective date:** 2026-12-19 · **Project:** Kharcha · **Maintainer:**
Arvind826688 (UnnatSystems)

## 1. Scope

This policy covers the Kharcha **software** (Android app, docs) and its
**repository** on GitHub.

## 2. The short version

Kharcha reads your **SMS notifications** to auto-log bank transactions and
stores everything **on your device only**. It has **no INTERNET
permission** — the OS prevents any network transmission. No accounts, no
telemetry, no analytics, no crash reporting.

## 3. Data the software processes (all local)

| Data | Source | Where it lives | Notes |
|---|---|---|---|
| Parsed transaction fields (amount, type, merchant, date, category) | incoming SMS | Room DB (app-private storage) | full SMS bodies are **not** stored — only parsed fields |
| Manual transactions, categories, accounts, attachments | your input | Room DB | attachments reference local files |
| Settings (currency, theme, PIN hash) | your choices | DataStore | PIN stored as salted PBKDF2 hash |
| Receipt images (temporarily) | camera | OCR → parsed fields | handled per CameraX flow |
| Voice input (transiently) | speech recognition | parsed intent | not persisted |

**What is NOT collected:** contacts, location, browsing, other apps' data,
and — critically — **nothing is transmitted anywhere** (no INTERNET
permission; [security.md](security.md) §4).

## 4. SMS disclosure (please read)

Granting READ_SMS/RECEIVE_SMS gives the app access to incoming SMS. It
processes messages **locally** to detect bank/UPI transaction patterns and
stores only the parsed transaction. Non-financial messages are ignored
entirely. Uninstalling removes the app and its database.

## 5. Android backup

`allowBackup=true` with backup/extraction rules — device-to-device and
cloud backup of app data follow **Android's** backup mechanisms governed
by those rules; review them before enabling cloud backups on your device
([spec-data.md](spec-data.md) §8).

## 6. Data the project's infrastructure processes (GitHub)

Repository interactions are governed by [GitHub's Privacy Statement](https://docs.github.com/en/site-policy/privacy-policies/github-privacy-statement).
The planned CI builds public source on runners — no user data exists in
the repo; no secrets are used. **Never attach real bank SMS or statements
to issues** — use the shipped sample fixtures.

## 7. Your rights

- **App data:** you are the controller and processor — export (CSV/Excel/
  JSON), inspect (the DB is app-private; export is the portable form),
  erase (uninstall / clear data).
- **Repository data:** for personal data in commits/issues you authored,
  open an issue and the maintainer will assist via GitHub's processes.
- The project performs no processing of personal data on behalf of its
  users ([research-log.md](research-log.md) R4).

## 8. Children

General-audience tool; no personal data is collected from anyone by the
project itself.

## 9. Changes

Material changes land as commits to this file with a new effective date and
a [changelog.md](changelog.md) note. Any feature adding network, sync, or
accounts (none planned — [plan.md](plan.md) §2) requires a plan revision,
an ADR, and a fresh review of this policy first.

## 10. Contact

Open an issue at https://github.com/Arvind826688/Kharcha/issues.