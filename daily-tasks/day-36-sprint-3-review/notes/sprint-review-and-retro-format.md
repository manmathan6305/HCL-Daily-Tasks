# Sprint Review & Retrospective Format Guide

## 1. Sprint Review (Demo) Checklist
- Demo **working software** directly via Swagger UI (`/swagger-ui.html`) or verified integration flows.
- Cover happy paths (`200`, `201 + Location`, `204`), content negotiation (`JSON` / `XML`), validation failures (`400 ProblemDetail`), and transactional guarantees (`@Transactional` rollback & `@Version` conflict).
- Keep backlog updated with Done vs Remaining items.

## 2. Sprint Retrospective Structure
1. **What Went Well**: Practices, tooling, and automated checks that prevented regressions.
2. **What to Improve**: Friction points or technical debt surfaced during consolidation.
3. **Action Items**: Concrete, owner-assigned tasks scheduled directly into the next Sprint backlog.
