# Day 38: JWT Authentication & Anti-IDOR Verification Report

## 1. Automated JWT & IDOR Integration Tests (`mvn -B -o test`)
- **`JwtAuthAndIdorTest`**: `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`)
  - **Login, 5-Min TTL, Refresh Rotation & Logout Revocation**:
    - `POST /api/v1/auth/login` returns `Bearer` access token (`expiresInSeconds: 300`) + refresh token.
    - Tampered JWT signature -> `401 Unauthorized` JSON.
    - Expired JWT (`exp < now`) -> `401 Unauthorized` JSON.
    - `POST /api/v1/auth/refresh` rotates the old refresh token `jti` (reusing old refresh token returns `401`) and issues a new working access token.
    - `POST /api/v1/auth/logout` revokes both `ACCESS` and `REFRESH` tokens in `revoked_tokens`; subsequent API/refresh calls return `401 Unauthorized`.
  - **Anti-IDOR Enforcement (`@ownership`)**:
    - `CUST001` (`ananya.rao`) reads `CUST001` accounts (`200 OK`) and receives `403 Forbidden` when attempting to read `ACC10002` (`CUST002`), `GET /api/v1/customers/CUST002/accounts`, or `POST /api/v1/transfers` debiting `ACC10002`.
    - `ROLE_TELLER` (`teller.kiran`) reads `ACC10002` (`200 OK`).
