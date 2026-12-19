# Spec — Errors (spec-errors)

Error handling across the app.

## 1. Error taxonomy

| Layer | Kind | Mechanism |
|---|---|---|
| SMS parse | non-financial sender / unparseable body | silent skip (`return`) — by design |
| SMS parse | unknown amount/type | skipped row |
| Import | empty file | early return (no-op) |
| Import | unknown date format | row skipped via `DateTimeParseException` handling (8-format ladder) |
| Import/Export | IO errors | propagate to caller; VM surfaces |
| Worker | recurring processing failure | `Result.retry()` (WorkManager backoff) |
| DB | schema drift | migration tests (instrumented) + exported schemas |
| Security | malformed stored PIN hash | `verifyPin` returns false (parts != 2) |
| Camera/OCR | no text found | empty extraction → manual entry |
| DB | schema drift | migration tests (instrumented) + exported schemas |

## 2. The silent-skip philosophy (SMS/imports)

Rows that don't parse are **skipped, not failed** — a bank SMS that matches
no pattern is not an error. Trade-off: silently dropped data. Mitigation:
the import summary surfaces counts (traced pattern in `ImportManager`);
SMS skips are invisible by design (documented).

## 3. Date-parsing resilience (the 8-format ladder)

ISO datetime → ISO date → 4 common regional patterns; first match wins.
Ambiguity risk: `dd/MM` vs `MM/dd` (both present — order decides). Tested
via `ImportExportTest` (CSV path); Excel/JSON paths share the ladder
(roadmap §2.3 tests).

## 4. Worker retry semantics

`RecurringTransactionWorker.doWork()` → try/success or `Result.retry()` —
WorkManager applies exponential backoff; no max-attempts cap is set
(documented; a `backoffCriteria` + attempt cap is roadmap polish).

## 5. Security error paths

| Case | Behavior |
|---|---|
| Corrupt `salt:hash` | verify fails (safe default = lockout, not bypass) |
| Biometric unavailable | PIN fallback |
| Wrong PIN | retry (rate-limit is not implemented — [security.md](security.md) §3 gap) |

## 6. Known gaps (documented, roadmap)

| Gap | Path |
|---|---|
| No global crash handler | roadmap §2.1 CI + future reporting decision |
| No import error report UI | candidate (per-row results) |
| Legacy-generation dead paths | removed with consolidation (§1.1) |
| Worker attempt cap | polish |

## 7. Message change policy

User-visible strings live in Compose screens (English-only —
[spec-i18n.md](spec-i18n.md)); behavior contracts (skip/retry semantics)
are the tested surface.