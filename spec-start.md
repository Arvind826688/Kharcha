# Spec — Getting Started (spec-start)

Zero to a build, then contributing.

## 1. Prerequisites

| Requirement | Version | Notes |
|---|---|---|
| JDK | 17 | compileOptions + kotlin jvmTarget |
| Android SDK | 34 (compile/target), 26 (min) | |
| Kotlin | 1.9.22 (KSP 1.9.22-1.0.17) | pinned — do not mix with kapt (see the committed error log lesson) |
| AGP | 8.2.2 | |
| Compose compiler | 1.5.8 extension | BOM 2024.02.01 |
| JitPack | enabled | in settings.gradle.kts (for Vico) |

## 2. Build & test

```bash
./gradlew assembleDebug        # debug APK
./gradlew test                 # unit: predictor, baseline, recurrence, security, import-export
./gradlew connectedAndroidTest # instrumented: DatabaseMigrationTest, HomeScreenTest
```

## 3. Which generation is which (important)

| Package | Role |
|---|---|
| `com.kharcha.app` | **The active app** (manifest namespace): full feature set |
| `com.example.kharcha` | Legacy/superseded: old screens, legacy Room DB, 0-byte `ExpenseViewModel` — removal planned ([roadmap.md](roadmap.md) §1.1) |

Work in `com.kharcha.app` only.

## 4. Sample data

`app/src/main/assets/` ships `sample_sms.txt` and
`sample_transactions.csv` — parser fixtures for `SmsParser` and
`ImportManager` tests.

## 5. Permissions at runtime

| Permission | Purpose | Notes |
|---|---|---|
| READ_SMS / RECEIVE_SMS | auto-parse bank SMS | **restricted** on Play — sideload or design degrade flow ([roadmap.md](roadmap.md) §3.1) |
| CAMERA | receipt OCR | runtime |
| USE_BIOMETRIC | unlock | runtime |

## 6. Troubleshooting

| Symptom | Cause | Fix |
|---|---|---|
| kapt `BackendException` / IR lowering errors | Kotlin version mismatch (the committed error log: kapt + Kotlin 2.0.21 vs pinned 1.9.22) | stay on the pinned toolchain; this project uses **KSP**, not kapt |
| `DatabaseMigrationTest` fails | wrong schema package (legacy vs active) | point it at `com.kharcha.app.data.database.KharchaDatabase` (roadmap §2.2) |
| SMS parsing does nothing on emulator | no SMS broadcast / permission | grant READ_SMS; send via `adb emu sms send` |
| POI heavy build | Apache POI is large by nature | expected; only used for Excel import/export |
| Duplicate screens confusion | legacy generation in-tree | see §3; active screens are `com.kharcha.app.ui.screens.*` |

## 7. Contributor quick-path

1. Read [plan.md](plan.md) §3 (two generations) before touching anything.
2. `./gradlew test` green.
3. Take a [roadmap.md](roadmap.md) §1/§2 item; follow
   [commits.md](commits.md).
4. SMS/permission changes need a [security.md](security.md) review.