# Glossary

Terms as used in this project's documentation.

## Data layer

**Room** — Android's SQLite ORM; `KharchaDatabase` (active:
`com.kharcha.app.data.database`).

**Entity** — a Room table (Transaction, Category, Account, Attachment).

**DAO** — data-access object with Flow-returning queries.

**Exported schema** — Room's JSON schema files (`app/schemas/`) enabling
migration tests.

**Migration** — version-to-version DB change; `DatabaseMigrationTest`
verifies them on device.

**KSP** — Kotlin Symbol Processing (Room/Hilt codegen — this project uses
KSP, **not kapt**).

**DataStore** — preferences storage (currency, theme, PIN state).

**Hilt** — DI framework (2.51, KSP); `AppModule`/`WorkerModule`.

## Capture engines

**SmsParser** — regex engine for Indian bank/UPI SMS (debit/credit/spent/
paid/transferred → amount, merchant, type).

**SMS receiver** — `SMS_RECEIVED` broadcast receiver (priority 999,
`BROADCAST_SMS`).

**ReceiptScanner** — CameraX capture → ML Kit text recognition → parsed
expense.

**VoiceInputParser** — speech → transaction intent.

## ML suite (on-device)

**SpendingPredictor** — weighted moving average (6-month window) over
monthly expense totals.

**BaselinePredictor** — baseline forecast model.

**AnomalyDetector** — deviation-based unusual-spend flags.

**BudgetRecommender** — history-derived budget suggestions.

**TFLiteModelInterface** — interface for future TF Lite models (no
binaries shipped).

## Import/Export

**ImportManager / ExportManager** — CSV (OpenCSV), Excel (Apache POI), JSON
(kotlinx-serialization) with an 8-format date-parsing ladder.

**Currency default** — from DataStore settings (display-only; no FX).

## Security

**PBKDF2WithHmacSHA256** — the PIN KDF (10k iterations, 256-bit, salted).

**PinManager** — DataStore-backed PIN state + biometric gate.

**BiometricPrompt** — the AndroidX biometric unlock.

**No-INTERNET guarantee** — the manifest omits INTERNET; the OS blocks all
network egress.

## Automation & UI

**WorkManager / CoroutineWorker** — background recurring-transaction
processing (retry on failure).

**RecurrenceHelper** — due-date computation for recurring transactions.

**BalanceWidgetProvider** — home-screen balance widget.

**Vico** — Compose charting library (Reports).

**Two generations** — `com.example.kharcha` (legacy, in-tree) vs
`com.kharcha.app` (active).

**ADR** — architecture decision record ([decisions.md](decisions.md)).