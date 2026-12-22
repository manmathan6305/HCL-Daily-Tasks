# `spring.jpa.hibernate.ddl-auto` vs Flyway Schema Migrations

## 1. Why Never Use `ddl-auto: update` or `create-drop` in Production
| Setting | Behavior | Risk / Use Case |
| :--- | :--- | :--- |
| `create` / `create-drop` | Drops and recreates tables | Data loss on every restart; toy demos only |
| `update` | Best-effort `ALTER TABLE` | Cannot safely rename columns, drop constraints, or backfill data; drifts across environments |
| **`validate`** | Verifies entities match existing DB schema and fails fast on mismatch | **Recommended with Flyway** |

---

## 2. Flyway Versioned Migrations (`db/migration`)
Flyway tracks applied scripts in `flyway_schema_history` using checksums and version order:
- `V1__init_schema.sql`: Creates `books`, `branches`, `bank_customers`, `bank_accounts`, `account_transactions`, `CHECK`/`FK` constraints, and composite indexes.
- `V2__seed_data.sql`: Inserts deterministic initial reference & sample rows once.

On startup:
1. Flyway runs any unapplied `V*__*.sql` migrations in a deterministic order.
2. Hibernate (`ddl-auto: validate`) verifies every `@Entity` and `@Column` matches the migrated schema.
3. Subsequent restarts skip already-applied migrations and preserve all persisted data.
