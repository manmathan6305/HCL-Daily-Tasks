# 📅 Day 27: REST Design Principles

## 📋 Task Overview
- **Topic:** `REST Design Principles`
- **Module / Sprint:** Week 5, Sprint 3 · Module 6
- **Daily Hands-on Task:** API Design Review: design the REST API for a "school library" on paper (resources, URLs, methods, status codes); then critique 10 badly designed endpoints (e.g., `GET /deleteBook?id=5`) and fix them.
- **Project Task:** Write the full API design table for your project (`Smart Banking & Financial Ledger`: resource, method, URL, request, response, status codes) extending the Sample REST Endpoints.
- **Deliverables:** `API design table` ([project-api-design-table.md](./deliverables/project-api-design-table.md), [school-library-api-design.md](./deliverables/school-library-api-design.md), [bad-endpoints-critique.md](./deliverables/bad-endpoints-critique.md))
- **Git Commit:** `day-27: rest-design-principles`
- **Done When Criteria:** `Every endpoint follows naming & status-code rules`

---

## 🏗️ Project Structure & Deliverables
```text
day-27-rest-design-principles/
├── deliverables/
│   ├── bad-endpoints-critique.md                  # 10 anti-pattern endpoints critiqued & fixed
│   ├── project-api-design-table.md                # Full Smart Banking REST API design table (18 endpoints)
│   └── school-library-api-design.md               # School Library REST API design (14 endpoints + HATEOAS)
├── notes/
│   ├── http-status-codes-playbook.md              # 200/201/204/400/401/403/404/409/422/500 guide
│   └── rest-principles-methods-and-idempotency.md # Resources vs actions, safety, idempotency, statelessness
├── verify_api_design.py                           # Automated linter verifying naming & status-code rules
└── README.md
```

---

## ⚙️ Verification
```bash
python verify_api_design.py
```
