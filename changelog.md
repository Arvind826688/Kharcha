# Changelog

All notable changes to this project are documented in this file.
The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased] — consolidation planned

Documented in [roadmap.md](roadmap.md) §1–2; **no code changed** during the
documentation restoration. Summary:

- Remove the legacy `com.example.kharcha` generation (incl. the 0-byte
  `ExpenseViewModel`) and re-target tests at the active DB.
- Remove committed dev artifacts (`.idea/`, `.vscode/`,
  `.kotlin/errors/*.log`).
- Native JNI stub: remove or give purpose (ADR-KH-1).
- CI (build + unit tests, pinned toolchain), LICENSE.

## [1.0.0] — as committed (2026-12-18)

### Added — active generation (`com.kharcha.app`)
- **Data**: Room database (transactions, categories, accounts, attachments)
  with Converters + Migrations; 4 exported schema versions under
  `app/schemas/`; DAOs; repositories; Hilt modules (app + worker);
  DataStore settings (currency, theme).
- **Capture**: manual add screen; SMS receiver (`BROADCAST_SMS`,
  priority 999) + parser with Indian bank/UPI regexes (debit/credit/
  spent/paid/transferred), merchant extraction, category guess;
  CameraX + ML Kit receipt scanning; voice input parser.
- **ML** (`ml/`): `SpendingPredictor` (weighted moving average over
  monthly expense totals; tested), `BaselinePredictor` (tested),
  `AnomalyDetector`, `BudgetRecommender`, `TFLiteModelInterface`
  (interface only).
- **Import/Export**: CSV (OpenCSV), Excel (Apache POI), JSON
  (kotlinx-serialization); 8 date-format parsers; currency from settings;
  tested for CSV.
- **Security**: PBKDF2-SHA256 PIN hashing (10k iterations, 16-byte salt)
  + verification (tested); biometric unlock; PinManager over DataStore.
- **Automation**: WorkManager `RecurringTransactionWorker` (Hilt
  EntryPoint) + recurrence helpers (tested).
- **UI**: Compose BOM 2024.02.01 + Material 3 + Vico charts; Home, Add,
  Categories, Reports, Settings, PinLock, Auth, ReceiptScan, VoiceInput
  screens; navigation graph; balance widget (`BalanceWidgetProvider`).
- **Tests**: unit (SpendingPredictor, BaselinePredictor, RecurrenceHelper,
  SecurityUtils, ImportExport) + instrumented (DatabaseMigration,
  HomeScreen) + legacy-generation tests.
- **Assets**: sample SMS + sample transactions CSV for parser testing.

### Added — legacy generation (`com.example.kharcha`, superseded)
- Earlier screens (Home/Add/Category/Reports/Prediction/Settings/PinLock),
  its own Room DB + DAOs, `ExpensePredictor`, widget, JNI activity —
  retained in-tree with a 0-byte `ExpenseViewModel.kt`; cleanup planned
  ([roadmap.md](roadmap.md) §1.1).
- Native C++ stub (`cpp/native-lib.cpp`, "Hello from C++") + CMake config.

### Also committed (flagged)
- `.idea/`, `.vscode/`, `.kotlin/errors/errors-1762899183267.log` (Kotlin
  2.0.21 kapt `BackendException` containing the author's machine path) —
  dev artifacts, removal planned.

### Known gaps (documented, not yet addressed)
- No CI; no LICENSE; legacy generation in-tree; native stub; README's
  "native library" claim qualifies as stub-only.

[1.0.0]: https://github.com/Arvind826688/Kharcha/releases/tag/v1.0.0