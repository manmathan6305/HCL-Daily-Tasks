# Profiles & `@ConfigurationProperties`

## 1. Type-Safe Externalized Config with `@ConfigurationProperties`
Unlike scattered `@Value("${...}")` annotations, `@ConfigurationProperties(prefix = "banking.service")` binds a cohesive group of externalized properties into an immutable Java 21 `record` (`BankingServiceProperties`):
- `environmentName` (`banking.service.environment-name`)
- `dailyTransferLimit` (`banking.service.daily-transfer-limit`)
- `otpExpirySeconds` (`banking.service.otp-expiry-seconds`)
- `supportEmail` (`banking.service.support-email`)
- `auditLogEnabled` (`banking.service.audit-log-enabled`)

Benefits:
- Strong typing (`BigDecimal`, `int`, `boolean`).
- Relaxed binding (`daily-transfer-limit` in YAML maps to `dailyTransferLimit` in Java).
- Single point of injection into services via constructor injection.

---

## 2. Profile Switching (`dev`, `test`, `prod`)
Spring Boot loads `application.yml` first, then overlays `application-{profile}.yml`:

| Setting | `dev` (`application-dev.yml`) | `test` (`application-test.yml`) | `prod` (`application-prod.yml`) |
| :--- | :--- | :--- | :--- |
| `server.port` | `8081` | `0` (random port) | `8082` |
| `banking.service.environment-name` | `DEVELOPMENT` | `TEST` | `PRODUCTION` |
| `banking.service.daily-transfer-limit` | `50000.00` | `10000.00` | `500000.00` |
| `banking.service.otp-expiry-seconds` | `300` | `60` | `120` |
| `banking.service.support-email` | `dev-support@hcl-banking.local` | `qa-support@hcl-banking.local` | `ops@hcl-banking.com` |
| `banking.service.audit-log-enabled` | `true` | `false` | `true` |

Switch active profile at runtime via:
```bash
mvn spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=prod"
# or
java -jar target/banking-service-0.1.0.jar --spring.profiles.active=prod --debug
```
