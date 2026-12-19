# Commits — Convention & History

Commit conventions plus the verified development history grounding
[changelog.md](changelog.md).

## 1. Convention

Conventional Commits style: `type: imperative summary` (lowercase, no
trailing period, ≤72 chars). Types: `feat`, `fix`, `test`, `ci`, `docs`,
`chore`, `build`, `refactor`. Dependabot-style bumps use the ecosystem's
own wording where they appear.

## 2. Remote-first workflow note

Changes land via the GitHub Contents API (file-by-file commits). **Default
branch: `master`** — pushes and any future CI must target `master`.

## 3. Verified history

### v1.0.0 — as committed (2026-12-18)
Two generations in one tree:

**Active (`com.kharcha.app`)** — Room DB (4 entities) + migrations/schemas,
Hilt (app + worker modules), DataStore settings, SMS receiver + parser
(Indian bank/UPI regexes), receipt OCR (CameraX + ML Kit), voice input, ML
suite (predictor/baseline/anomaly/budget + TFLite interface), CSV/Excel/
JSON import-export (OpenCSV/POI/kotlinx-serialization), PBKDF2 PIN +
biometric, WorkManager recurrence, balance widget, Compose M3 + Vico
screens. Tests: 5 unit files + 2 instrumented files. Sample SMS/CSV
fixtures.

**Legacy (`com.example.kharcha`)** — earlier screens, own Room DB,
0-byte `ExpenseViewModel.kt`, the JNI hello-stub's target activity.

**Also committed** — `.idea/`, `.vscode/`,
`.kotlin/errors/errors-1762899183267.log` (Kotlin 2.0.21 kapt
`BackendException` with the author's machine path — while the project pins
Kotlin 1.9.22 + KSP).

### Documentation restoration (2026-12-19)
`docs:` batch adding the 22-file documentation system with README
cross-links. No CI gate exists to verify it; validated by the restoration's
own file-count and trace checks.

## 4. Lessons encoded

1. **Two generations in one repo is a bug factory** — duplicate screens,
   DBs, and a 0-byte ViewModel; consolidation is the top roadmap item
   ([roadmap.md](roadmap.md) §1).
2. **Toolchain drift breaks builds silently** — the committed error log
   proves kapt-on-newer-Kotlin failed locally; CI toolchain pinning is the
   cure ([spec-ci.md](spec-ci.md) §1).
3. **Restricted permissions shape distribution** — READ_SMS means
   sideload-first until an ADR chooses the Play path
   ([spec-delivery.md](spec-delivery.md) §4).
4. **Dev artifacts leak paths** — the error log contains an author machine
   path; gitignore discipline (roadmap §1.2).

## 5. Pending maintainer decisions (recorded, not acted on)

- LICENSE selection (MIT suggested to match the org) — roadmap §4.
- Legacy generation removal order — roadmap §1.1.
- Native stub remove-vs-purpose — ADR-KH-1.
- SMS/Play-policy path — roadmap §3.1.
- TF Lite: wire or remove — roadmap §3.3.

## 6. Documentation commits

Docs land as `docs:` commits. Docs-only batches must not touch
`app/src/**` or Gradle files; the (future) CI pipeline is the
no-regression guard once it lands ([spec-ci.md](spec-ci.md) §2).