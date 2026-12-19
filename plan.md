# Kharcha — Project Plan

**Kharcha** — an Android personal expense tracker built with Kotlin,
Jetpack Compose, Hilt, Room, DataStore, SMS parsing, on-device ML, and a
native C++ stub.

> **Status: In Progress — with a dual-generation caveat.** The repo carries
> two package generations: `com.example.kharcha` (legacy; a 0-byte
> `ExpenseViewModel`, a committed Kotlin compiler error log, and the
> CMake/JNI stub) and **`com.kharcha.app` (the active app** — the manifest
> namespace, with the full feature set). This plan documents the active
> generation and flags the cleanup ([plan.md](plan.md) §3,
> [roadmap.md](roadmap.md) §1).

---

## 1. Objectives

1. **Track expenses automatically and manually**: manual entry plus SMS
   auto-parse (Indian bank/UPI patterns), receipt OCR, and voice input.
2. **Insight, not just storage**: spending prediction, anomaly detection,
   budget recommendation (all on-device heuristics/ML interfaces).
3. **Own your data**: CSV/Excel/JSON export/import, PIN+biometric lock,
   Room persistence with exported migration schemas, recurring-transaction
   automation, home-screen balance widget.

## 2. Scope

### In scope
- **Data**: Room (transactions, categories, accounts, attachments) with
  4 exported schema versions + migration tests; DataStore settings
  (currency, theme).
- **Capture**: manual add; SMS receiver + parser (debit/credit regexes,
  merchant extraction, category guess); CameraX + ML Kit receipt OCR;
  voice input parser.
- **ML** (`ml/`): `SpendingPredictor` (weighted moving average, tested),
  `BaselinePredictor`, `AnomalyDetector`, `BudgetRecommender`,
  `TFLiteModelInterface` (interface for future TF Lite models).
- **Import/Export**: CSV (OpenCSV), Excel (Apache POI), JSON
  (kotlinx-serialization), multi-format date parsing, currency from
  settings.
- **Security**: PBKDF2-SHA256 PIN hashing (10k iterations), biometric
  unlock, DataStore-backed pin state.
- **Automation**: WorkManager recurring-transaction worker (Hilt
  EntryPoint), recurrence helpers.
- **UI**: Compose Material 3 + Vico charts; Home, Add, Categories,
  Reports, Settings, PinLock, Auth, ReceiptScan, VoiceInput screens;
  balance widget (`BalanceWidgetProvider`).

### Out of scope (explicitly)
- **Cloud sync / accounts / backend** — local-only (the manifest has no
  INTERNET permission).
- **TF Lite model binaries** — only the interface exists.
- **Multi-currency conversion** — currency is a display setting.
- **iOS/desktop**.

## 3. Architecture status (honest table)

| Area | State |
|---|---|
| `com.kharcha.app` (active) | Implemented (traced): full stack below |
| `com.example.kharcha` (legacy) | Present but **superseded** — 0-byte `ExpenseViewModel.kt`, older screens, its own Room DB; cleanup planned |
| Committed dev artifacts | `.idea/`, `.vscode/`, **`.kotlin/errors/errors-*.log`** (Kotlin 2.0.21 kapt failure w/ author's machine path) — cleanup planned |
| Native JNI (`cpp/native-lib.cpp`) | **Hello-world stub only** ("Hello from C++") — the README's "native library" claim must be qualified |
| Tests | Unit: `SpendingPredictorTest`, `BaselinePredictorTest`, `RecurrenceHelperTest`, `SecurityUtilsTest`, `ImportExportTest`, legacy `ExpenseDaoTest`/`ExpenseViewModelTest`; Instrumented: `DatabaseMigrationTest`, `HomeScreenTest` |
| CI | **Missing** — no workflows |
| LICENSE | **Missing** |

## 4. Requirements (traceable, active generation)

| # | Requirement | Status | Evidence |
|---|---|---|---|
| FR-1 | Room persistence (4 entities: transaction, category, account, attachment) | Implemented (traced) | `data/entity/*`, `KharchaDatabase` |
| FR-2 | Schema migrations 1→4 with exported schemas | Implemented (traced) | `app/schemas/*.json`, `DatabaseMigrationTest` |
| FR-3 | Hilt DI (app + worker modules) | Implemented (traced) | `di/AppModule`, `di/WorkerModule` |
| FR-4 | DataStore settings (currency, theme) | Implemented (traced) | `data/datastore/SettingsDataStore` |
| FR-5 | SMS auto-parse (Indian bank/UPI patterns, merchant extraction) | Implemented (traced) | `sms/SmsParser`, `sms/SmsReceiver` |
| FR-6 | SMS permissions declared (READ_SMS, RECEIVE_SMS) | Implemented (declared) | `AndroidManifest.xml` |
| FR-7 | Receipt OCR via CameraX + ML Kit | Implemented (traced) | `ocr/ReceiptScanner`, deps |
| FR-8 | Voice input parsing | Implemented (traced) | `voice/VoiceInputParser` |
| FR-9 | Spending prediction (weighted moving average) | Implemented (tested) | `ml/SpendingPredictor` + test |
| FR-10 | Anomaly detection + budget recommendation | Implemented (traced) | `ml/AnomalyDetector`, `BudgetRecommender` |
| FR-11 | TFLite model interface | Interface only | `ml/TFLiteModelInterface` |
| FR-12 | CSV/Excel/JSON import + export | Implemented (traced) | `importexport/ImportManager`, `ExportManager` |
| FR-13 | PIN lock (PBKDF2-SHA256, 10k iter) + biometric | Implemented (tested) | `util/SecurityUtils` + test, `security/PinManager` |
| FR-14 | Recurring transactions via WorkManager | Implemented (traced) | `worker/RecurringTransactionWorker`, `util/RecurrenceHelper` |
| FR-15 | Balance widget on home screen | Implemented (traced) | `widget/BalanceWidgetProvider` |
| FR-16 | Charts (Vico) on reports | Implemented (traced) | `ui/screens/ReportsScreen`, deps |
| FR-17 | Native C++ library (JNI) | **Stub only** | `cpp/native-lib.cpp` = "Hello from C++" |
| FR-18 | CI | **Missing** | no workflows |
| FR-19 | LICENSE | **Missing** | `license: null` |

## 5. Milestones

| Milestone | Status |
|---|---|
| M1 — Active app generation (data/capture/ML/IO/security) | Implemented (traced) |
| M2 — Legacy generation + dev artifacts cleanup | **Planned** — [roadmap.md](roadmap.md) §1 |
| M3 — CI (build + unit tests) | **Planned** — [roadmap.md](roadmap.md) §2 |
| M4 — SMS Play-policy documentation | **Planned** — [roadmap.md](roadmap.md) §3 |
| M5 — LICENSE | **Planned** — [roadmap.md](roadmap.md) §4 |

## 6. Risks & mitigations

| Risk | Mitigation |
|---|---|
| Dual package generations confuse builds/contributors | roadmap §1 — delete legacy `com.example.kharcha` (the 0-byte VM alone breaks nothing but hygiene; the manifest namespace is `com.kharcha.app`) |
| Committed compiler error log leaks author machine path | roadmap §1 — remove `.kotlin/errors/` |
| READ_SMS is a restricted Play permission | roadmap §3 — document the Play-policy path or degrade to manual/import |
| kapt/Kotlin version mismatch (the committed error log: Kotlin 2.0.21 kapt failure vs pinned 1.9.22) | roadmap §2 — CI pins the JDK/toolchain; keep Kotlin 1.9.22 + KSP consistent |
| No CI | roadmap §2 |
| No LICENSE | roadmap §4 |