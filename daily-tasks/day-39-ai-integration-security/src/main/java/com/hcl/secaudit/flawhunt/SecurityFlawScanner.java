package com.hcl.secaudit.flawhunt;

import java.util.ArrayList;
import java.util.List;

/**
 * Automated flaw detector scanning AI-generated security snippets for the 10 planted security flaws.
 */
public final class SecurityFlawScanner {

    private SecurityFlawScanner() {}

    public static List<String> scanSnippet(String rawCode) {
        String code = rawCode.replaceAll("//.*", "");
        List<String> findings = new ArrayList<>();
        if (code.contains("\"/api/**\"") && code.contains("permitAll()")) {
            findings.add("FLAW_BROAD_PERMIT_ALL");
        }
        if (code.contains("\"/actuator/**\"") && code.contains("permitAll()")) {
            findings.add("FLAW_ACTUATOR_EXPOSED");
        }
        if (code.contains("setAllowedOrigins(List.of(\"*\"))") && code.contains("setAllowCredentials(true)")) {
            findings.add("FLAW_CORS_WILDCARD_CREDENTIALS");
        }
        if (code.contains("csrf.disable()") && code.contains("SessionCreationPolicy.IF_REQUIRED")) {
            findings.add("FLAW_CSRF_DISABLED_STATEFUL");
        }
        if (code.contains("SECRET = \"secret123\"")) {
            findings.add("FLAW_HARDCODED_WEAK_SECRET");
        }
        if (code.contains("Jwts.builder()") && !code.contains(".expiration(") && !code.contains(".setExpiration(")) {
            findings.add("FLAW_NO_JWT_EXPIRATION");
        }
        if (code.contains("log.info") && code.contains("token")) {
            findings.add("FLAW_TOKEN_IN_LOGS");
        }
        if (code.contains("Jwts.builder()") && !code.contains("\"type\"")) {
            findings.add("FLAW_MISSING_TOKEN_TYPE");
        }
        if (code.contains("NoOpPasswordEncoder")) {
            findings.add("FLAW_PLAINTEXT_PASSWORD_ENCODER");
        }
        if (code.contains("@EnableWebSecurity") && !code.contains("@EnableMethodSecurity")) {
            findings.add("FLAW_MISSING_ENABLE_METHOD_SECURITY");
        }
        if (code.contains("@PreAuthorize(\"hasRole('CUSTOMER')\")") && !code.contains("ownership")) {
            findings.add("FLAW_MISSING_OWNERSHIP_IDOR");
        }
        return findings;
    }
}
