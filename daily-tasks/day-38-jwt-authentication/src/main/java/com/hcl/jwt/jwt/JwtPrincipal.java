package com.hcl.jwt.jwt;

public record JwtPrincipal(String username, String role, String customerId, String jti) {
}
