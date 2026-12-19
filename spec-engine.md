# Spec — Engine (spec-engine)

The capture and intelligence engines: SMS parsing, ML suite, OCR/voice.

## 1. SMS engine (`sms/`, `receiver/`)

**Flow:** `SMS_RECEIVED` broadcast (priority 999, `BROADCAST_SMS` permission)
→ `SmsReceiver` → `SmsParser.parseSms(sender, body)` → repositories.

**Parser logic (traced, 102 lines):**
1. `isFinancialSms(sender)` gate (known bank/payment senders).
2. Type: debited/spent/paid → EXPENSE; credited/received → INCOME.
3. Amount: 6 regexes (`debited…rs X`, `credited…`, `spent…`, `received…`,
   `paid…`, `transferred…`) with comma stripping.
4. Merchant: `(?:to|at|from) Capitalized…` / `UPI-…` patterns.
5. Category guess via `CategoryRepository`; persist via
   `TransactionRepository`.

## 2. ML suite (`ml/`)

| Component | Algorithm | Status |
|---|---|---|
| `SpendingPredictor` | weighted moving average over monthly expense totals (6-month window, weights 0.1/0.15/0.2/0.2/0.175/0.175, normalized); <2 months → last month's total | Implemented + tested |
| `BaselinePredictor` | baseline model | Implemented + tested |
| `AnomalyDetector` | deviation-based flags | Implemented (traced) |
| `BudgetRecommender` | suggested budgets from history | Implemented (traced) |
| `TFLiteModelInterface` | interface for future TF Lite models | **Interface only** (no model binaries) |

All on-device; no network (the manifest has no INTERNET permission).

## 3. Receipt OCR (`ocr/`) & voice (`voice/`)

- `ReceiptScanner`: CameraX capture → ML Kit text recognition →
  amount/merchant extraction → `ReceiptScanViewModel`.
- `VoiceInputParser` + `VoiceInputViewModel`: speech → parsed transaction
  intent.

## 4. Recurrence engine

`RecurrenceHelper` computes next-due dates; the WorkManager worker runs it
periodically, creating transactions on schedule with retry on failure
(traced).

## 5. Security engine (`util/SecurityUtils`, `security/PinManager`)

- `hashPin`: PBKDF2WithHmacSHA256, 10,000 iterations, 256-bit key,
  16-byte SecureRandom salt → `salt:hash` hex.
- `verifyPin`: re-derive + constant-ish compare (string equals — noted in
  [security.md](security.md) §3).
- `PinManager`: DataStore-backed PIN state; biometric unlock via the
  Biometric library.

## 6. Test coverage (unit)

| Test | Covers |
|---|---|
| `SpendingPredictorTest` | WMA math, month grouping, edge cases |
| `BaselinePredictorTest` | baseline model |
| `RecurrenceHelperTest` | due-date computation |
| `SecurityUtilsTest` | PIN hash/verify round-trip |
| `ImportExportTest` | CSV path |

Instrumented: `DatabaseMigrationTest`, `HomeScreenTest`.

## 7. Complexity

| Path | Cost |
|---|---|
| SMS parse | O(regexes × body) — tiny |
| Prediction | O(transactions) grouping + O(window) WMA |
| Import | O(rows × columns) with per-row date parsing |