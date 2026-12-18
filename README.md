# Kharcha

An Android personal expense tracker built with Kotlin, Jetpack Compose, Hilt, Room, DataStore, and a C++ JNI native library.

**Status:** In Progress (Android app with Room schema migrations, Hilt DI, Compose UI, and instrumented tests)

## Key Capabilities

- **Expense & Transaction Persistence** (`data/db/KharchaDatabase.kt`, `data/dao/`): Room database with exported migration schemas (`1.json`–`4.json`) and `DatabaseMigrationTest.kt`.
- **Dependency Injection & Preferences**: Hilt (`di/DatabaseModule.kt`) and Jetpack DataStore.
- **Smart Categorization & Import** (`ml/ExpensePredictor.kt`, `assets/sample_sms.txt`, `assets/sample_transactions.csv`): Expense prediction helper and sample SMS/CSV transaction parsing inputs.
- **Native NDK Support** (`app/src/main/cpp/native-lib.cpp`): CMake-configured C++ JNI module.

## Architecture

```mermaid
flowchart TD
    UI["Jetpack Compose UI & NavGraph"] --> DI["Hilt DI (DatabaseModule)"]
    DI --> Room["Room Database (KharchaDatabase + DAOs)"]
    UI --> ML["ExpensePredictor (ml/)"]
    UI --> JNI["Native C++ Library (cpp/native-lib.cpp)"]
```

## Quick Start

### Prerequisites
- Android Studio (JDK 17, Android SDK 34, NDK)

### Build
```bash
./gradlew assembleDebug
```

## Tech Stack
- Kotlin, Jetpack Compose (BOM 2024.02.01), Material 3, Hilt, Room (KSP), DataStore, Android NDK (CMake/C++).

## License
No license file is currently present in this repository.