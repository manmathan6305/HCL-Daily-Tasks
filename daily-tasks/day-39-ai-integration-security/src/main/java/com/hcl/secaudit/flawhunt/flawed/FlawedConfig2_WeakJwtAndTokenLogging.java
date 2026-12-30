package com.hcl.secaudit.flawhunt.flawed;

/**
 * Trainer AI-Generated Security Snippet #2 (INTENTIONALLY FLAWED FOR REVIEW — NOT ACTIVE BEAN).
 *
 * Planted Flaws:
 *  2A. Hard-coded weak secret ("secret123" < 256 bits) inside source code.
 *  2B. Missing JWT expiration (`setExpiration` omitted -> perpetual tokens).
 *  2C. Sensitive token logged in plaintext (`log.info("Bearer token: {}", token)`).
 *  2D. Missing token `type` claim check (refresh token accepted as access token).
 */
public final class FlawedConfig2_WeakJwtAndTokenLogging {

    private FlawedConfig2_WeakJwtAndTokenLogging() {}

    public static String aiGeneratedSnippet() {
        return """
                private static final String SECRET = "secret123"; // FLAW 2A: hardcoded weak key (< 256 bits)

                public String generateToken(String username) {
                    return Jwts.builder()
                            .setSubject(username)
                            // FLAW 2B: no expiration set
                            // FLAW 2D: no type=ACCESS claim
                            .signWith(SignatureAlgorithm.HS256, SECRET.getBytes())
                            .compact();
                }

                public String extractUser(String token) {
                    log.info("Validating token: {}", token); // FLAW 2C: raw JWT written to logs
                    return Jwts.parser().setSigningKey(SECRET.getBytes()).parseClaimsJws(token).getBody().getSubject();
                }
                """;
    }
}
