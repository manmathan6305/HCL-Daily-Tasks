# Day 26: Profile Switching & Actuator Verification Log

## 1. Maven Automated Smoke Tests (`mvn -o package`)
- `DevProfileSmokeTest`: `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0`
- `ProdProfileSmokeTest`: `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0`
- Total: `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`)

---

## 2. Live Runtime Verification (`dev` vs `prod`)

### `dev` Profile (`--spring.profiles.active=dev`, port `8081`)
- `GET http://localhost:8081/actuator/health`:
```json
{"status":"UP","components":{"diskSpace":{"status":"UP"},"ping":{"status":"UP"}}}
```
- `GET http://localhost:8081/api/v1/system/config`:
```json
{"serviceName":"banking-service","activeProfiles":["dev"],"environmentName":"DEVELOPMENT","dailyTransferLimit":50000.0,"otpExpirySeconds":300,"supportEmail":"dev-support@hcl-banking.local","auditLogEnabled":true,"seededBranchCount":3}
```

### `prod` Profile (`--spring.profiles.active=prod`, port `8082`)
- `GET http://localhost:8082/actuator/health`:
```json
{"status":"UP","components":{"diskSpace":{"status":"UP"},"ping":{"status":"UP"}}}
```
- `GET http://localhost:8082/api/v1/system/config`:
```json
{"serviceName":"banking-service","activeProfiles":["prod"],"environmentName":"PRODUCTION","dailyTransferLimit":500000.0,"otpExpirySeconds":120,"supportEmail":"ops@hcl-banking.com","auditLogEnabled":true,"seededBranchCount":3}
```
