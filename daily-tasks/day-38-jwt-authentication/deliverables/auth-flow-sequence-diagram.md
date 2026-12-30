# Day 38: JWT Authentication & Anti-IDOR Flow Diagram

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant Filter as JwtAuthenticationFilter
    participant Auth as AuthController (/api/v1/auth)
    participant JWT as JwtService + RevokedTokenRepo
    participant API as BankingController + @ownership

    Client->>Auth: POST /api/v1/auth/login (username, password)
    Auth->>JWT: Authenticate via BCrypt & generate ACCESS (5m) + REFRESH (7d)
    Auth-->>Client: 200 OK { accessToken, refreshToken, expiresInSeconds: 300 }

    Client->>Filter: GET /api/v1/accounts/ACC10001 (Authorization: Bearer accessToken)
    Filter->>JWT: Verify signature, exp, type=ACCESS, and not revoked
    Filter->>API: Populate SecurityContext (JwtPrincipal: CUST001)
    API-->>Client: 200 OK (ownership verified)

    Client->>Filter: GET /api/v1/accounts/ACC10002 (CUST001 token -> CUST002 account)
    Filter->>API: @PreAuthorize("@ownership.canAccessAccount('ACC10002', auth)")
    API-->>Client: 403 Forbidden (IDOR blocked)

    Client->>Auth: POST /api/v1/auth/refresh { refreshToken }
    Auth->>JWT: Verify type=REFRESH, revoke old jti, issue new token pair
    Auth-->>Client: 200 OK { newAccessToken, newRefreshToken }

    Client->>Auth: POST /api/v1/auth/logout (Bearer accessToken + refreshToken)
    Auth->>JWT: Persist both jtis in revoked_tokens
    Auth-->>Client: 204 No Content

    Client->>Filter: GET /api/v1/accounts/ACC10001 (revoked accessToken)
    Filter-->>Client: 401 Unauthorized (revoked token rejected)
```
