# Decisions (Architecture Decision Records)

Significant decisions with lasting consequences, newest last. Format:
context → decision → consequences → status. Verified against the code before
recording.

---

## ADR-KH-1: Native JNI stub (PROPOSED: remove or give purpose)

- **Status:** Proposed (2026-12-19, documentation pass)
- **Context:** `cpp/native-lib.cpp` returns "Hello from C++"; its JNI symbol
  targets the **legacy** `com.example.kharcha` activity; CMake + NDK add
  build weight for zero features.
- **Proposal:** Remove `cpp/` + the NDK/CMake config until a real native
  feature exists (recommend), or wire it to the active generation with a
  purpose.
- **Consequences:** (+) Smaller build, honest README; (−) re-adding later
  is trivial via the same CMake template.
- **Decision needed from:** repo owner. No action in this docs pass.

## ADR-KH-2: KSP over kapt for Room/Hilt

- **Status:** Accepted (active generation)
- **Context:** kapt is slower and broke on Kotlin 2.0.21 (the committed
  error log) while KSP is the modern path.
- **Decision:** Room 2.6.1 + Hilt 2.51 both via KSP.
- **Consequences:** (+) Faster builds; forward-compatible Kotlin;
  (−) KSP version must match Kotlin exactly (`1.9.22-1.0.17` — pinned).
  The error log is the cautionary tale ([commits.md](commits.md) §4).

## ADR-KH-3: SMS auto-capture as a core capture mode

- **Status:** Accepted (initial design; reaffirmed with Play-policy
  research)
- **Context:** Manual entry loses to automation; Indian bank SMS is a
  reliable transaction stream.
- **Decision:** READ_SMS/RECEIVE_SMS + regex parsing; parsed fields stored,
  bodies discarded.
- **Consequences:** (+) The app's differentiating feature; (−) Play-
  restricted permission (sideload distribution documented —
  [spec-delivery.md](spec-delivery.md) §4); privacy surface documented
  ([privacy-policy.md](privacy-policy.md) §4).

## ADR-KH-4: On-device heuristics before ML models

- **Status:** Accepted (initial design)
- **Context:** TF Lite models would need training data and APK weight.
- **Decision:** Ship statistical heuristics (WMA predictor, anomaly
  detector, budget recommender) + a `TFLiteModelInterface` for later.
- **Consequences:** (+) Works offline, tested, tiny; (−) the TF Lite
  dependency (2.14) is currently dead weight — remove-or-wire is roadmap
  §3.3.

## ADR-KH-5: PBKDF2 PIN + biometric gate (with documented gaps)

- **Status:** Accepted (initial; gaps documented)
- **Context:** Local expense data warrants a lock; biometrics alone can be
  bypassed at OS level.
- **Decision:** PBKDF2-SHA256 PIN (10k/256-bit, salted) + BiometricPrompt.
- **Consequences:** (+) Tested, standard KDF; (−) 10k iterations is light,
  no attempt rate-limiting, plain-equals compare — all documented in
  [security.md](security.md) §3 with the uplift path ([roadmap.md](roadmap.md)
  §3.2).

## ADR-KH-6: Room schema exports + migration tests

- **Status:** Accepted (initial design; reaffirmed)
- **Context:** Schema drift is the classic Room data-loss bug.
- **Decision:** `room.schemaLocation` exported; `DatabaseMigrationTest`
  runs migrations on device.
- **Consequences:** (+) Migration regressions caught; (−) schemas are
  currently mixed across generations — consolidation must re-target the
  active package ([roadmap.md](roadmap.md) §2.2).

## ADR-KH-7: No network, ever (so far)

- **Status:** Accepted (initial design; verified)
- **Context:** Expense data is highly sensitive; cloud sync invites scope
  creep.
- **Decision:** The manifest omits INTERNET — an OS-level guarantee.
- **Consequences:** (+) Strongest possible privacy posture; (−) no sync
  (export/import is the transport).