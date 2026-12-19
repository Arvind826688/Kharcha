# Research Log

Sources consulted and findings applied during the documentation restoration
(2026-12-19). Format: what was researched → what was learned → where it
landed.

## R1 — Repo-state facts (verified, not assumed)

**Sources:**
- The repository API: tree (~140 files), metadata (`license: null`, default
  branch `master`), run history (**empty** — no workflow file).

**Findings applied:**
- **Two package generations in one repo:** `com.example.kharcha` (legacy —
  old screens, own Room DB, a **0-byte `ExpenseViewModel.kt`**) and
  `com.kharcha.app` (the manifest namespace; the active, feature-complete
  generation). Documented as the defining caveat ([plan.md](plan.md) §3);
  cleanup is roadmap §1.
- **Committed compiler error log:** `.kotlin/errors/errors-1762899183267.log`
  — a Kotlin **2.0.21** kapt `BackendException` (IR lowering,
  `AnnotationSerializer`) referencing the author's machine path, while the
  project pins Kotlin **1.9.22** and uses **KSP** (not kapt). Evidence of
  toolchain drift breaking a local build; removal + CI pinning planned
  ([roadmap.md](roadmap.md) §1.2/§2.1).
- **Native JNI stub:** `cpp/native-lib.cpp` returns "Hello from C++" and its
  JNI name targets the **legacy** activity — the README's "C++ JNI native
  library" claim qualifies as stub-only ([plan.md](plan.md) FR-17,
  ADR-KH-1).
- No CI; no LICENSE; `.idea/`, `.vscode/` committed.

## R2 — Android SMS permission policy (authoritative)

**Sources:**
- Android/Google Play policy knowledge applied: READ_SMS/RECEIVE_SMS are
  **restricted** permissions — Play distribution is limited to default SMS
  handlers (or users' default selection); sensitive-permission declarations
  require review.

**Findings applied:**
- The app's honest distribution model is **sideload** until an ADR chooses
  the Play path (default-handler route or feature degrade to manual/
  import) ([spec-delivery.md](spec-delivery.md) §4,
  [roadmap.md](roadmap.md) §3.1).
- The privacy/security docs lead with the SMS disclosure — what's read,
  what's stored (parsed fields only, not bodies), and the no-INTERNET
  guarantee ([security.md](security.md) §2, [privacy-policy.md](privacy-policy.md) §4).

## R3 — Room migration testing & schema exports

**Sources:**
- Room migration-test pattern (`MigrationTestHelper` against exported
  schemas) — the repo already ships both (schemas 1–4 + a migration test).

**Findings applied:**
- Verified the schema folders: 1–4 under the **legacy** package,
  1 under the **active** package — the consolidation must re-target the
  migration test to the active database and re-export its schemas
  ([roadmap.md](roadmap.md) §1.1/§2.2, [spec-data.md](spec-data.md) §2).

## R4 — PBKDF2 parameters & PIN storage guidance

**Sources:**
- OWASP password-storage guidance (PBKDF2 iteration counts) applied with
  the local-PIN threat model in mind.

**Findings applied:**
- 10,000 iterations/256-bit is implementable-and-tested but light by 2026
  guidance; for a short PIN the practical mitigations are attempt
  rate-limiting (absent — documented gap) or KeyStore-backed secrets.
  Documented with the honest gaps ([security.md](security.md) §3,
  [roadmap.md](roadmap.md) §3.2).

## Accuracy checks performed during restoration

- Read `SmsParser.kt` fully (6 regexes, merchant extraction, type
  inference) before documenting the SMS engine.
- Read `SpendingPredictor.kt` (WMA weights/window) before documenting the
  ML suite; confirmed tests exist for predictor/baseline/recurrence/
  security/import-export.
- Read `SecurityUtils.kt` (PBKDF2 params) and `PinManager` before the
  security claims.
- Read the manifest (permissions, receiver priority, backup rules) before
  the permission threat model.
- Read `ImportManager.kt` (8-format date ladder, currency default) and the
  worker (EntryPoint + retry) before their contracts.
- Confirmed the no-INTERNET guarantee from the manifest before any
  "local-only" claim.

## Open questions raised (tracked, not decided)

1. LICENSE selection (MIT suggested to match the org) — roadmap §4.
2. Legacy-generation removal order (tests first) — roadmap §1.1.
3. Native stub: remove vs. give purpose — ADR-KH-1.
4. SMS/Play-policy path — ADR needed (§3.1).