# Spec — Data (spec-data)

Room schema, migrations, settings, and import/export contracts.

## 1. Active Room database (`com.kharcha.app.data.database.KharchaDatabase`)

| Entity | Fields (traced) |
|---|---|
| `TransactionEntity` | id, amount, type (EXPENSE/INCOME), category, date (epoch millis), note, account, recurring flags |
| `CategoryEntity` | id, name, color/icon, type |
| `AccountEntity` | id, name, balance |
| `AttachmentEntity` | id, transaction ref, uri/path |

DAOs expose Flow-based queries (`TransactionDao`, `CategoryDao`,
`AccountDao`, `AttachmentDao`); `Converters` handle type conversions;
`Migrations`/`DatabaseMigrations` carry version steps.

## 2. Schema history (exported under `app/schemas/`)

| Version | Package | File |
|---|---|---|
| 1–4 | `com.example.kharcha.data.db` (legacy) | `…/1.json`–`4.json` |
| 1 | `com.kharcha.app.data.database` (active) | `…/1.json` |

⚠️ The legacy schemas belong to the superseded generation (removal planned
with test re-targeting — [roadmap.md](roadmap.md) §1.1/§2.2).

## 3. Settings (DataStore)

`SettingsDataStore`: currency (drives import/export defaults), theme —
Flow-based, consumed by `SettingsViewModel` and the import/export managers.

## 4. Import contract (`importexport/ImportManager`, 233 lines)

| Aspect | Behavior |
|---|---|
| Formats | CSV (OpenCSV), Excel (POI), JSON (kotlinx-serialization) |
| Header matching | lowercased/trimmed header row; column-mapped |
| Date parsing | 8 formatters in order: ISO datetime, ISO date, `yyyy-MM-dd HH:mm:ss`, `yyyy-MM-dd`, `dd/MM/yyyy`, `MM/dd/yyyy`, `dd-MM-yyyy`, `MM-dd-yyyy` |
| Currency | default from settings when the row omits it |
| Categories | auto-create missing categories via `CategoryRepository` |

Export (`ExportManager`) mirrors these formats with the same
header/currency conventions.

## 5. Sample fixtures (`app/src/main/assets/`)

`sample_sms.txt` (bank-SMS bodies for `SmsParser` fixtures) and
`sample_transactions.csv` (import fixtures).

## 6. Recurring transactions

`RecurrenceHelper` (two generations — active:
`com.kharcha.app.util.RecurrenceHelper`) computes due dates/next
occurrences; `RecurringTransactionWorker` (WorkManager `CoroutineWorker`,
Hilt EntryPoint) processes them with retry-on-exception.

## 7. Widget data

`BalanceWidgetProvider` reads current balance from the repository and
updates `balance_widget.xml` layout remotely.

## 8. Backup rules

`res/xml/backup_rules.xml` + `data_extraction_rules.xml` govern
`allowBackup=true` — Room DB + DataStore are backed up unless excluded;
review against the PIN threat model ([security.md](security.md) §3).