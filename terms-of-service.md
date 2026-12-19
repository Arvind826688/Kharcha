# Terms of Service

**Effective date:** 2026-12-19 · **Project:** Kharcha · **Maintainer:**
Arvind826688 (UnnatSystems)

These terms govern use of the Kharcha **source code, APKs, documentation,
and repository services** (issues, PRs). By cloning, building, installing,
or contributing, you agree to them. **The repository currently carries no
LICENSE file** — until one is added ([roadmap.md](roadmap.md) §4), default
copyright terms apply: all rights reserved by the author, with implicit
permission for personal/educational use of the code as published.

## 1. What this software is (and is not)

A **local Android expense tracker** with SMS auto-capture (Indian bank/UPI
patterns), receipt OCR, voice input, on-device ML insights, and
CSV/Excel/JSON import-export. It is not: a financial advisor, a bank
product, a synced service, or a guaranteed-accurate parser (SMS/OCR
extraction is heuristic — verify entries).

## 2. Data responsibility

Your financial data stays on-device ([privacy-policy.md](privacy-policy.md)
§3). You are responsible for backups (the built-in export) and for the
accuracy of auto-parsed entries. Do not rely on the app as your only
record of transactions.

## 3. Permission awareness

By granting READ_SMS/RECEIVE_SMS/CAMERA you enable the automatic-capture
features; revoke any time (features degrade to manual entry). The full
permission posture is documented ([security.md](security.md) §2).

## 4. Acceptable use (repository services)

- Be civil; no harassment, hate, or abuse ([GitHub Community Guidelines](https://docs.github.com/en/site-policy/github-terms/github-community-guidelines) as baseline).
- No spam, advertising, or malicious payloads; no CI abuse.
- **Never attach real bank SMS, statements, or receipts to issues** — use
  the shipped sample fixtures.

The maintainer may remove content or restrict repository features for
violations.

## 5. Contributions

- Welcome within the documented scope ([plan.md](plan.md) §2) — the
  consolidation items ([roadmap.md](roadmap.md) §1) are the priority.
- Contribution licensing awaits the LICENSE decision (§1).
- Conventions: [commits.md](commits.md); SMS/permission changes need a
  [security.md](security.md) review; new managers need unit tests
  ([spec-engine.md](spec-engine.md) §6 pattern).

## 6. Warranty and liability

Provided **"AS IS", WITHOUT WARRANTY OF ANY KIND** (and without a license
grant beyond the implicit personal-use permission noted in §1); the authors
are **not liable** for any claim or damages — including mis-parsed
transactions, data loss (export is the backup path), and security
limitations of a local app (documented gaps: PIN attempt rate-limiting,
10k PBKDF2 iterations — [security.md](security.md) §3).

## 7. Availability

Best-effort, zero-SLA personal project. No CI exists yet
([spec-ci.md](spec-ci.md) §1); releases start once the checklist runs.

## 8. Third-party services

- **GitHub** hosts the project under [GitHub's Terms](https://docs.github.com/en/site-policy/github-terms/github-terms-of-service).
- The app contacts **no third-party services** (no INTERNET permission;
  [privacy-policy.md](privacy-policy.md) §3).

## 9. Changes to these terms

Changes land as commits to this file with a new effective date and a
[changelog.md](changelog.md) note. Continued use of repository services
after a change constitutes acceptance.

## 10. Contact

Open an issue at https://github.com/Arvind826688/Kharcha/issues.