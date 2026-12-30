# JWT Lifecycle, Revocation & Anti-IDOR Ownership Checks

## 1. JWT Structure & Signing Hygiene
- **Header + Payload + Signature**: Signed with HMAC-SHA256 (`Keys.hmacShaKeyFor(...)`) using a Base64-encoded >= 256-bit key loaded from `security.jwt.secret` (`${JWT_SECRET:...}`), validated at startup.
- **Claims**: `sub` (username), `jti` (UUID), `type` (`ACCESS` vs `REFRESH`), `role`, `customerId`, `iat`, `exp`.
- **Short-Lived Access + Refresh Rotation**: Access tokens expire in **5 minutes** (`300000 ms`); `/api/v1/auth/refresh` validates `type=REFRESH`, revokes the old refresh `jti`, and issues a new pair.
- **Logout Revocation**: `/api/v1/auth/logout` persists `jti` in `revoked_tokens` so logged-out tokens are immediately rejected with `401`.

---

## 2. Preventing IDOR (Insecure Direct Object Reference)
Role checks alone (`hasRole("CUSTOMER")`) allow `CUST001` to guess `ACC10002` and read/debit `CUST002`'s funds!
`AccountOwnershipGuard` (`@ownership`) enforces object-level authorization via `@PreAuthorize`:
- `TELLER` / `ADMIN` can inspect accounts per role rules.
- `CUSTOMER` can access `/api/v1/accounts/{accountNumber}`, `/api/v1/customers/{customerId}/accounts`, and initiate `/api/v1/transfers` **only** when the resource's `customerId` matches the `customerId` claim in their verified JWT.
