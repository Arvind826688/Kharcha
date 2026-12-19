# Play Listing — Hands-on Scenarios

Guided, self-verifying scenarios for Kharcha. Each play: goal, steps,
expected outcome. **No CI exists yet** — Plays 1–4 map to committed tests
(run locally); the rest trace real flows on a device.

## Play 1 — Unit suite (the current verification set)

- **Goal:** run the tested engines headless.
- **Steps:** `./gradlew test`.
- **Expected:** `SpendingPredictorTest` (WMA math), `BaselinePredictorTest`,
  `RecurrenceHelperTest` (due dates), `SecurityUtilsTest` (PIN
  hash/verify), `ImportExportTest` (CSV) pass.
- **Why Play 1:** CI doesn't exist ([spec-ci.md](spec-ci.md) §1) — this is
  the whole verification story today.

## Play 2 — PIN lock round-trip

- **Goal:** the security engine.
- **Steps:** set a PIN in Settings → lock → unlock with it → enable
  biometric → relaunch.
- **Expected:** PBKDF2-verified unlock; biometric prompt appears; wrong
  PIN fails safely (lockout without rate-limit — documented gap,
  [security.md](security.md) §3).

## Play 3 — SMS auto-capture (emulator)

- **Goal:** the differentiating feature.
- **Steps:** grant READ_SMS → `adb emu sms send <bank-sender> "Debited Rs.
  250.00 to SWIGGY"` → open Home.
- **Expected:** an expense transaction (250, merchant "SWIGGY", category
  guess) appears without manual entry.
- **Mechanics:** [spec-engine.md](spec-engine.md) §1.

## Play 4 — Import/export round-trip

- **Goal:** data ownership.
- **Steps:** export CSV → wipe app data (or second device) → import the
  CSV.
- **Expected:** transactions + categories restored; currency from
  settings; 8-format date ladder handles the export format.

## Play 5 — Receipt OCR

- **Goal:** the camera path.
- **Steps:** ReceiptScan → photograph a printed receipt.
- **Expected:** ML Kit extracts text → amount/merchant prefilled in the
  add form (verify manually — OCR is heuristic).

## Play 6 — Recurring transaction worker

- **Goal:** background automation.
- **Steps:** create a monthly recurring expense → set device date past the
  due date (or trigger the worker via `adb`) → check Home.
- **Expected:** the worker created the occurrence; retry semantics on
  failure ([spec-engine.md](spec-engine.md) §4).

## Play 7 — Reports & prediction

- **Goal:** the insight layer.
- **Steps:** log 2+ months of expenses → open Reports (charts) → check the
  prediction surface.
- **Expected:** Vico charts render history; `SpendingPredictor`'s weighted
  average appears (cross-check against the test's math).

## Play 8 — Balance widget

- **Goal:** glanceable state.
- **Steps:** add the widget to the launcher → add an expense.
- **Expected:** widget balance updates.

## Play 9 — Contributor onboarding path

- **Goal:** clone → green → first change.
- **Steps:**
  1. Plays 1–2. 2. Read [plan.md](plan.md) §3 (two generations!) and work
     only in `com.kharcha.app`.
  3. Take a [roadmap.md](roadmap.md) §1/§2 item (legacy cleanup or a
     manager test); follow [commits.md](commits.md).
  4. SMS/permission changes need a [security.md](security.md) review.
- **Exit:** `./gradlew test` green on your branch; CI green once it exists.