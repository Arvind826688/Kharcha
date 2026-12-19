# Spec — Backend Services & Interfaces (spec-backend)

Modules, DI, build configuration.

## 1. Project layout (active generation `com.kharcha.app`)

```
app/src/main/java/com/kharcha/app/
  KharchaApp / MainActivity        # application + activity (Hilt)
  data/  dao/ database/ datastore/ entity/ model/ repository/
  di/    AppModule, WorkerModule   # Hilt
  ml/    predictor, baseline, anomaly, budget, TFLite iface
  ocr/ voice/ sms/ receiver/       # capture engines
  security/ util/ (SecurityUtils, RecurrenceHelper)
  importexport/ ExportManager, ImportManager
  navigation/ NavGraph, AppNavigation
  ui/    auth/ home/ screens/ settings/ theme/
  viewmodel/
  widget/ BalanceWidgetProvider
  worker/ RecurringTransactionWorker
```

(Legacy `com.example.kharcha/**` coexists — [plan.md](plan.md) §3.)

## 2. Build configuration (`app/build.gradle.kts`)

| Aspect | Value |
|---|---|
| namespace / appId | `com.kharcha.app` |
| compile/target/min SDK | 34 / 34 / 26 |
| version | 1.0 (code 1) |
| Java/Kotlin | 17 (desugaring enabled) |
| Compose | BOM 2024.02.01, compiler ext 1.5.8, Material 3 1.2.0 |
| Room | 2.6.1 via **KSP** (schemaLocation exported) |
| Hilt | 2.51 via KSP |
| Kapt | none (intentional — see the committed error-log lesson) |
| Serialization | kotlinx-serialization-json 1.6.2 |

Key deps: DataStore 1.0.0, security-crypto 1.1.0-alpha06, biometric 1.1.0,
WorkManager 2.9.0, CameraX 1.3.1, ML Kit text-recognition 16.0.0,
TensorFlow Lite 2.14 (interface only), Vico charts 1.13.1, OpenCSV 5.7.1,
Apache POI 5.2.3, mockk/robolectric-equivalents for tests.

## 3. DI graph (Hilt)

| Module | Provides |
|---|---|
| `AppModule` | DB, DAOs, repositories, DataStore |
| `WorkerModule` | worker-scoped deps via `EntryPoint` |

`@Singleton` services: `SmsParser`, `ImportManager`, `ExportManager`,
ML components. `KharchaApp` is the `@HiltAndroidApp`.

## 4. Manifest surface

| Element | Detail |
|---|---|
| Permissions | CAMERA, READ_SMS, RECEIVE_SMS, USE_BIOMETRIC |
| Receiver | `.sms.SmsReceiver` — `SMS_RECEIVED`, priority 999, `BROADCAST_SMS` |
| Backup | allowBackup=true + rules XMLs |
| Feature | camera (not required) |

## 5. Version catalog (`gradle/libs.versions.toml`)

Partial adoption: AGP 8.2.2, Kotlin 1.9.22, KSP — most app deps are
direct-string in the module file (catalog alignment is roadmap polish).

## 6. Repositories

`settings.gradle.kts`: google, mavenCentral, **jitpack** (Vico).
`secrets.template` documents optional ML Kit cloud credentials — the app
falls back to mock/sample data without keys (documented; no keys in tree).

## 7. Observability

No logging framework in the active generation (Log.* only in spots); no
crash reporting. Unit tests are the primary feedback channel.