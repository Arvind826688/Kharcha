# Roadmap

Future work for **Kharcha**, strictly within the declared scope: a local
Android expense tracker with automatic capture (SMS/OCR/voice), on-device
insights, and data ownership. The first block is **repo consolidation**;
feature work stays inside the original vision.

Legend: 🔎 researched (see [research-log.md](research-log.md)) · 🧪 test strategy known · 📄 spec exists

## Next (v1.1.0) — consolidation

### 1.1 Remove the legacy generation 📄
Delete `java/com/example/kharcha/**` (superseded by `com.kharcha.app`, the
manifest namespace) — including the 0-byte `ExpenseViewModel.kt`, the old
screens, and the legacy Room database. Keep `app/schemas/` for the **active**
`com.kharcha.app.data.database.KharchaDatabase` (the legacy
`com.example.kharcha.data.db` schema files go with it — verify which
database the migration test targets first).
- Tests: `DatabaseMigrationTest` re-targeted to the active DB.

### 1.2 Remove committed dev artifacts 📄
`.idea/`, `.vscode/`, and especially **`.kotlin/errors/errors-*.log`**
(a Kotlin 2.0.21 kapt failure log containing the author's machine path) —
git rm + gitignore.

### 1.3 Native stub decision 📄
`cpp/native-lib.cpp` is "Hello from C++" wired to the **legacy** activity's
JNI name. Either (a) remove cpp/CMake entirely (no current feature needs
native code) or (b) give it a real purpose. Recommend (a) until a
performance-critical feature exists — recorded in
[decisions.md](decisions.md) ADR-KH-1.

## Then (v1.2.0) — verification & hygiene

### 2.1 CI 🧪
No workflows exist. Add: JDK 17 → `assembleDebug` → `test` (unit suite:
predictor/baseline/recurrence/security/import-export) → optional emulator
job for `DatabaseMigrationTest` + `HomeScreenTest`.
- The committed error log (kapt on Kotlin 2.0.21 vs project pin 1.9.22)
  shows exactly why the toolchain must be pinned in CI.

### 2.2 Migration-test alignment 🧪
After §1.1, ensure `DatabaseMigrationTest` uses
`com.kharcha.app.data.database.KharchaDatabase` and the correct schema
folder; add a schema-hash assertion per version.

### 2.3 Test the remaining managers 🧪
`ImportManager` (multi-format date parsing, Excel path),
`SmsParser` (regex table incl. merchant extraction),
`AnomalyDetector`/`BudgetRecommender` — pure logic, unit-testable now.

## Later (v1.3.0) — product hardening

### 3.1 SMS permission strategy 📄🔎
READ_SMS/RECEIVE_SMS are **restricted permissions** on Google Play (only
default SMS handlers may get them). Document the compliance path or
design the degrade-to-manual/import flow. Until Play distribution is a
goal, sideload-only is fine — state it.

### 3.2 PBKDF2 iteration uplift 🧪
10,000 iterations is 2026-light for a PIN (OWASP-ish guidance suggests
higher for password storage; for a 4-6 digit PIN + biometric the risk is
different — document the threat model and consider 100k+ or
KeyStore-backed). Tracked in [security.md](security.md) §3.

### 3.3 TF Lite integration or interface removal 📄
`TFLiteModelInterface` is unused scaffolding; either wire a real model or
remove the dependency (tensorflow-lite 2.14 is a heavy APK cost for an
unused interface).

## Explicitly out of scope (do not add without a plan revision)

Cloud sync/accounts · web/desktop clients · investment tracking ·
multi-currency conversion · ads.

## Release checklist (every version)

1. CI green (build + unit tests; emulator job when enabled) — [spec-ci.md](spec-ci.md)
2. [changelog.md](changelog.md) updated (Keep a Changelog)
3. Version bumped in `app/build.gradle.kts` (versionCode/Name)
4. [commits.md](commits.md) convention respected; docs cross-links intact