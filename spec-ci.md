# Spec — CI (spec-ci)

Current state: **none**. The plan.

## 1. Current state (verified)

- No `.github/workflows/` file (only the PR template).
- Run history **empty**.
- The committed `.kotlin/errors/` log (kapt `BackendException` on Kotlin
  2.0.21 while the project pins 1.9.22) is evidence that **toolchain
  drift already broke local builds once** — CI pinning is the cure.

## 2. Planned pipeline (roadmap §2.1)

```yaml
triggers:  push → master, pull_request → master
permissions: contents: read

jobs:
  build (ubuntu-latest, JDK 17 temurin, gradle cache)
    - ./gradlew assembleDebug --no-daemon
    - ./gradlew test --no-daemon          # unit suite
    - upload reports on failure
  instrumented (ubuntu-latest + API 34 emulator, optional/nightly)
    - ./gradlew connectedAndroidTest      # DatabaseMigrationTest, HomeScreenTest
```

## 3. Gate design

| Gate | Catches |
|---|---|
| assembleDebug | Kotlin/KSP/Room/Hilt compile; resource/link errors |
| test | predictor/baseline/recurrence/security/import-export regressions |
| instrumented | DB migrations + home screen (device-level) |

## 4. What's missing (honest)

| Gap | Plan |
|---|---|
| No CI at all | roadmap §2.1 |
| Toolchain pinning docs (JDK/Kotlin/KSP alignment) | spec-start §1 + CI env |
| No Dependabot | add with CI (gradle ecosystem) |
| Instrumented tests need emulator minutes | nightly/optional job |

## 5. Hygiene rules

1. Main stays green; docs-only pushes keep it green.
2. Toolchain upgrades ride with a passing CI run — never bump Kotlin/kapt
   casually (the committed error log is the cautionary tale).
3. New managers land with unit tests ([spec-engine.md](spec-engine.md) §6
   pattern).