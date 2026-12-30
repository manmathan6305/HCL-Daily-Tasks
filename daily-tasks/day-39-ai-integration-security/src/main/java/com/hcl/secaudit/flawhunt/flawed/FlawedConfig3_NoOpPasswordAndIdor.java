package com.hcl.secaudit.flawhunt.flawed;

/**
 * Trainer AI-Generated Security Snippet #3 (INTENTIONALLY FLAWED FOR REVIEW — NOT ACTIVE BEAN).
 *
 * Planted Flaws:
 *  3A. Plaintext NoOpPasswordEncoder (passwords stored unhashed).
 *  3B. Missing @EnableMethodSecurity (controller @PreAuthorize annotations silently ignored).
 *  3C. Missing object-level ownership check on /api/v1/accounts/{accountNumber} (IDOR vulnerability).
 */
public final class FlawedConfig3_NoOpPasswordAndIdor {

    private FlawedConfig3_NoOpPasswordAndIdor() {}

    public static String aiGeneratedSnippet() {
        return """
                @Configuration
                @EnableWebSecurity
                // FLAW 3B: missing @EnableMethodSecurity
                public class InsecureMethodConfig {
                    @Bean
                    public PasswordEncoder passwordEncoder() {
                        return NoOpPasswordEncoder.getInstance(); // FLAW 3A: plaintext password storage
                    }
                }

                @GetMapping("/api/v1/accounts/{accountNumber}")
                @PreAuthorize("hasRole('CUSTOMER')") // FLAW 3C: role-only check allows CUST001 to read CUST002!
                public AccountDto getAccount(@PathVariable String accountNumber) {
                    return service.findById(accountNumber);
                }
                """;
    }
}
