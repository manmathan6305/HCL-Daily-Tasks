# DTO Records vs Entities & The Mapping Layer

## 1. Why Never Return Domain Entities Directly from Controllers
1. **Security & Data Leakage**: Entities hold internal fields (`BookEntity#internalCatalogNotes`, `AccountEntity#internalRiskScore`) that clients must never see or overwrite (mass assignment vulnerability).
2. **Contract Stability**: Renaming an internal database column or entity field should not silently break external JSON API consumers.
3. **Immutability**: Java 21 `record` DTOs (`CreateBookRequest`, `BookResponse`, `CreateAccountRequest`, `AccountResponse`) are concise, immutable data carriers with automatic Jackson serialization/deserialization.

---

## 2. Mapping Layer (`BookMapper`, `AccountMapper`)
Dedicated `@Component` mapper beans isolate transformation logic between layers:
```text
Client JSON -> Request DTO Record -> Mapper -> Domain Entity -> InMemoryRepository
Client JSON <- Response DTO Record <- Mapper <- Domain Entity <- Service
```
`BookControllerTest` and `AccountControllerTest` explicitly assert that `internalCatalogNotes` and `internalRiskScore` do **not** appear in serialized JSON responses.
