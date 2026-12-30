# Spring Security Filter Chain, BCrypt & RBAC Guide

## 1. Authentication (AuthN) vs Authorization (AuthZ)
- **Authentication (AuthN)**: Verifies *who* the caller is (`CustomUserDetailsService` loads `AppUserEntity` from `app_users`; `BCryptPasswordEncoder` verifies salted password hashes).
- **Authorization (AuthZ)**: Verifies *what* the authenticated principal is allowed to do using **both**:
  1. **URL-based rules** in `SecurityFilterChain` (`requestMatchers(HttpMethod.POST, "/api/v1/books/**").hasRole("ADMIN")`).
  2. **Method-level security** (`@EnableMethodSecurity` + `@PreAuthorize("hasAnyRole('TELLER','ADMIN')")`).

---

## 2. Role vs Authority
- In Spring Security, `hasRole("ADMIN")` automatically checks for the `ROLE_ADMIN` `GrantedAuthority`, whereas `hasAuthority("ROLE_ADMIN")` checks the exact string.
- Custom `JsonAuthenticationEntryPoint` (`401 Unauthorized`) and `JsonAccessDeniedHandler` (`403 Forbidden`) write RFC 7807 `ProblemDetail` JSON responses instead of HTML login redirects.

---

## 3. CSRF & CORS for Stateless APIs
- **CSRF**: Disabled (`AbstractHttpConfigurer::disable`) ONLY because the API uses stateless HTTP Basic / Bearer tokens (no browser session cookies).
- **CORS**: Explicitly restricted to known frontend origins (`http://localhost:3000`, `http://localhost:5173`) with `allowCredentials(false)`.
