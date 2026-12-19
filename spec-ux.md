# Spec — UX (spec-ux)

The expense-tracking experience.

## 1. Product shape

Local-first expense tracking with three capture modes (manual, SMS-auto,
OCR/voice), a dashboard home, reports with charts, and a lock screen. The
balance widget keeps totals visible without opening the app.

## 2. Screens (active generation)

| Screen | Purpose |
|---|---|
| Home | transaction list, filters/sorts (`FilterType`, `SortType`), totals |
| AddTransaction | manual entry (amount/type/category/date/note/account) |
| Categories | category management |
| Reports | charts (Vico) + category breakdowns |
| Settings | currency, theme, security, import/export |
| PinLock / Auth | PIN + biometric gate |
| ReceiptScan | camera → OCR flow |
| VoiceInput | speech → parsed transaction |

## 3. Interaction rules

| Flow | Behavior |
|---|---|
| SMS arrives | bank SMS → transaction auto-created (user-editable later) |
| Receipt scan | camera → OCR → prefilled add form |
| Voice | parsed amount/merchant → prefilled add form |
| Recurring | worker creates scheduled transactions in background |
| Import | file picker → mapped rows → categories auto-created |
| Lock | PIN/biometric gate before Home |

## 4. UX principles

1. **Capture friction is the enemy** — three automatic capture paths exist
   precisely so manual entry is the fallback, not the norm.
2. **Local-first trust** — no accounts, no sync; export is the backup
   story.
3. **Insight surfaces** — prediction/anomaly/budget appear in dedicated
   screens rather than buried.
4. **Privacy-first defaults** — PIN/biometric gate; widget shows balance
   (user opt-in surface).

## 5. UX anti-goals (scope)

No cloud sync, no social features, no investment tracking, no
multi-currency conversion, no ads ([plan.md](plan.md) §2).