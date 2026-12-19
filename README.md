# README — Kharcha

An Android personal expense tracker built with Kotlin, Jetpack Compose,
Hilt, Room, DataStore, SMS parsing, on-device ML heuristics, and receipt
OCR.

![Kotlin](https://img.shields.io/badge/Kotlin-1.9-purple)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-green)
![License](https://img.shields.io/badge/license-TODO-yellow)

**Status: In Progress.** The active app generation (`com.kharcha.app`) is
feature-rich and partially tested; the repo also carries a superseded
legacy generation (`com.example.kharcha`) and committed dev artifacts —
consolidation is the top roadmap item ([roadmap.md](roadmap.md) §1). The
honest status table is [plan.md](plan.md) §3.

## Key Capabilities (Verified in Source)

- **Expense & Transaction Persistence** (`data/`): Room database with
  exported migration schemas (4 versions) + `DatabaseMigrationTest`;
  transactions, categories, accounts, attachments; DataStore settings.
- **Automatic capture**: SMS receiver + parser with Indian bank/UPI regexes
  (debit/credit/spent/paid, merchant extraction); receipt OCR via CameraX +
  ML Kit; voice input parser.
- **On-device ML** (`ml/`): `SpendingPredictor` (weighted moving average,
  tested), `BaselinePredictor` (tested), `AnomalyDetector`,
  `BudgetRecommender`, TFLite interface (model binaries not included).
- **Import/Export**: CSV (OpenCSV), Excel (Apache POI), JSON
  (kotlinx-serialization) with 8 date-format parsers.
- **Security**: PBKDF2-SHA256 PIN hashing (tested) + biometric unlock.
- **Automation & UI**: WorkManager recurring transactions (tested helper);
  Compose Material 3 + Vico charts; home-screen balance widget.

## Architecture

```mermaid
flowchart TD
    UI["Jetpack Compose UI & NavGraph"] --> VM["ViewModels"]
    VM --> Repo["Repositories"]
    Repo --> Room["Room Database (+ Migrations)"]
    VM --> ML["ml/ (Predictor, Anomaly, Budget)"]
    SMS["SmsReceiver"] --> Parser["SmsParser"] --> Repo
    Worker["WorkManager (Recurring)"] --> Repo
    IO["ImportExport (CSV/Excel/JSON)"] --> Repo
    Repo --> Settings["DataStore (currency, theme)"]
```

## Quick Start

### Prerequisites
- Android Studio (JDK 17, Android SDK 34)

### Build & test
```bash
./gradlew assembleDebug
./gradlew test
./gradlew connectedAndroidTest   # migration + home-screen tests (device)
```

## Documentation

| Document | Purpose |
|---|---|
| [plan.md](plan.md) | Objectives, scope, honest status table |
| [roadmap.md](roadmap.md) | Consolidation + verification plan |
| [changelog.md](changelog.md) | Version history (Keep a Changelog) |
| [spec-engine.md](spec-engine.md) | ML suite, SMS parsing, recurrence |
| [spec-backend.md](spec-backend.md) | Modules, DI, build |
| [spec-data.md](spec-data.md) | Room schema, migrations, import/export |
| [spec-ux.md](spec-ux.md) | Screens & flows |
| [spec-delivery.md](spec-delivery.md) | Packaging & release |
| [spec-ci.md](spec-ci.md) | CI plan |
| [spec-errors.md](spec-errors.md) | Error handling |
| [spec-i18n.md](spec-i18n.md) | Localization posture |
| [spec-visual.md](spec-visual.md) | Presentation standards |
| [spec-start.md](spec-start.md) | Getting-started guide |
| [security.md](security.md) | Threat model (SMS + PIN + biometrics) |
| [privacy-policy.md](privacy-policy.md) | Data handling (SMS content!) |
| [terms-of-service.md](terms-of-service.md) | Usage terms |
| [research-log.md](research-log.md) | Research sources & findings |
| [glossary.md](glossary.md) | Terminology |
| [decisions.md](decisions.md) | Architecture decision records |
| [commits.md](commits.md) | Commit conventions & history |
| [play-listing.md](play-listing.md) | Hands-on scenarios |

## Tech Stack
- Kotlin 1.9, Jetpack Compose (BOM 2024.02.01) + Material 3 + Vico,
  Hilt 2.51, Room 2.6.1 (KSP), DataStore, WorkManager, CameraX + ML Kit,
  OpenCSV + Apache POI, security-crypto + biometric.

## License
No license file is currently present in this repository — tracked in
[commits.md](commits.md) §5.