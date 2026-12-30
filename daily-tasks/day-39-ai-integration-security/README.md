# 📅 Day 39: AI Integration (Security) — Flaw Hunt & Config Audit

## 📋 Task Overview
- **Topic:** `AI Integration (Security)` (`Reviewing Copilot-generated security configs; identifying flaws in AI auth code`)
- **Module / Sprint:** Week 7, Sprint 4 · Module 7
- **Hands-on Task:** Audit 3 trainer-provided AI-generated Spring Security configurations (`FlawedConfig1`, `FlawedConfig2`, `FlawedConfig3`), detect all 11 planted security flaws (`SecurityFlawScanner`), and deliver the hardened implementation.
- **Project Task:** Review Smart Banking `SecurityFilterChain` with Copilot, accept/reject suggestions with verification, and log findings in [AI-USAGE.md](./deliverables/AI-USAGE.md).
- **Deliverables:** [flaw-hunt-report.md](./deliverables/flaw-hunt-report.md) + [AI-USAGE.md](./deliverables/AI-USAGE.md)
- **Git Commit:** `day-39: ai-integration-security`
- **Done When Criteria:** `All planted flaws found`

---

## ⚙️ Build & Verification
```bash
mvn test
```
