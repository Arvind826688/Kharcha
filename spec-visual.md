# Spec — Visual (spec-visual)

Presentation standards: UI theming, docs, naming.

## 1. UI visual contract

| Element | Spec |
|---|---|
| Framework | Jetpack Compose + Material 3 (BOM 2024.02.01) |
| Theme | `Theme.Kharcha` (values/themes.xml + values-night), dynamic color via `ui/theme/*` |
| Charts | Vico (compose-m3) on Reports |
| Typography | Material 3 defaults (`ui/theme/Type.kt`) |
| Icons | material-icons-extended |

## 2. Screens inventory (active generation)

Home (list+filters), AddTransaction, Categories, Reports, Settings,
PinLock, Auth, ReceiptScan, VoiceInput — plus the balance widget
(`balance_widget.xml`).

## 3. Documentation standards

- Mermaid diagrams match the active module graph (README's updated).
- Statuses exactly: **Implemented (traced)**, **Implemented (tested)**,
  **Planned**, **Proposed**, **Out of scope**.
- The two-generation reality is stated wherever ambiguity is possible
  ([plan.md](plan.md) §3).
- Naming: Kotlin camelCase; composables PascalCase; docs kebab-case.

## 4. Badges (README header)

| Badge | Source |
|---|---|
| Kotlin/Compose | static shields (verified versions) |
| CI | none exists — omitted until a workflow passes |
| License | TODO shield (honest — no LICENSE yet) |

## 5. Widget presentation

`BalanceWidgetProvider` + `widget_info.xml` — a glanceable balance;
updates driven by data changes (traced provider pattern).