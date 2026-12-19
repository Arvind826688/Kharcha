# Spec — i18n (spec-i18n)

Localization posture for Kharcha.

## 1. Current state (and why)

- **UI language:** English only — Compose strings inline.
- **Domain bias:** the SMS parser and date ladder are **Indian-market
  oriented** (Rs./UPI patterns, dd/MM ordering) — a deliberate scope choice
  ([plan.md](plan.md) §1), not an i18n gap.

## 2. What is already locale-safe

| Aspect | State |
|---|---|
| Storage | epoch-millis dates (locale-neutral) |
| Amounts | Double + currency **string from settings** (no conversion math) |
| SMS regexes | explicit, case-insensitive, currency-marked |
| Import dates | explicit 8-format ladder (documented ambiguity — [spec-errors.md](spec-errors.md) §3) |
| RTL | `supportsRtl=true` (manifest) |

## 3. Boundaries (documented, accepted)

- Inline Compose strings must move to `res/values/strings.xml` before any
  locale work.
- The currency setting is display-only (no FX conversion) — localization
  doesn't change that.

## 4. Rules for contributors

1. New UI strings → `values/strings.xml` + `stringResource` — no hardcode.
2. Dates: epoch millis at rest; format at render with explicit patterns.
3. Currency: from settings; never parse locale-formatted money in logic
   (the SMS parser handles the bank format explicitly).

## 5. Revisit triggers

Open an ADR before localizing if non-Indian-market users are targeted —
that also implies an SMS-pattern generalization (bank senders, currency
symbols), which is a scope conversation ([decisions.md](decisions.md)).