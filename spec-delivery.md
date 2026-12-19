# Spec — Delivery (spec-delivery)

Packaging, signing, release process.

## 1. Packaging shape

| Aspect | Value |
|---|---|
| Type | Android app (single module `:app`) |
| minSdk / targetSdk | 26 / 34 |
| Version | 1.0 (versionCode 1) |
| Signing | none configured (debug only) |
| Distribution | sideload (Play blocked by READ_SMS unless policy path taken — [roadmap.md](roadmap.md) §3.1) |

## 2. Build recipes

```bash
./gradlew assembleDebug
./gradlew test
./gradlew connectedAndroidTest   # device/emulator
```

## 3. Release process (checklist — proposed to start)

1. CI green (build + unit tests) — [spec-ci.md](spec-ci.md).
2. [changelog.md](changelog.md) updated; versionCode/Name bumped.
3. Add signing config (keystore **not** committed); `assembleRelease`.
4. Tag `vX.Y.Z`; attach the APK to a GitHub release.
5. Docs cross-links intact.

## 4. Sensitive-permission gates

READ_SMS/RECEIVE_SMS are Play-restricted. Two honest paths:
- **Sideload distribution** (current reality) — document it.
- **Play submission** — requires the default-SMS-handler policy route or
  removing SMS (manual/import remains) — ADR needed
  ([roadmap.md](roadmap.md) §3.1).

## 5. Rollback

APK downgrade via versionCode; data survives (Room DB under app data).
Uninstall = full erasure (subject to Android backup rules —
[spec-data.md](spec-data.md) §8).

## 6. Dependencies weight note

Apache POI + TF Lite are heavy APK contributors while Excel/TF models are
secondary features — APK-size review is roadmap polish (§3.3).