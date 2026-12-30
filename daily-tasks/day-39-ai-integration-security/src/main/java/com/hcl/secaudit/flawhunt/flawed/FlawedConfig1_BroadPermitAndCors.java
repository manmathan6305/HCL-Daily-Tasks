package com.hcl.secaudit.flawhunt.flawed;

/**
 * Trainer AI-Generated Security Snippet #1 (INTENTIONALLY FLAWED FOR REVIEW — NOT ACTIVE BEAN).
 *
 * Planted Flaws:
 *  1. Broad permitAll(): `.requestMatchers("/api/**", "/actuator/**").permitAll()` leaves admin & actuator open.
 *  2. Misconfigured CORS: `allowedOrigins("*")` combined with `allowCredentials(true)`.
 *  3. Blind CSRF disable on stateful session auth (`SessionCreationPolicy.IF_REQUIRED` + formLogin).
 */
public final class FlawedConfig1_BroadPermitAndCors {

    private FlawedConfig1_BroadPermitAndCors() {}

    public static String aiGeneratedSnippet() {
        return """
                http
                    .csrf(csrf -> csrf.disable()) // FLAW 1C: stateful session auth with CSRF disabled
                    .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                    .cors(cors -> cors.configurationSource(req -> {
                        CorsConfiguration c = new CorsConfiguration();
                        c.setAllowedOrigins(List.of("*")); // FLAW 1B: wildcard origin + credentials=true
                        c.setAllowCredentials(true);
                        return c;
                    }))
                    .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/**", "/actuator/**").permitAll() // FLAW 1A: overly broad permitAll
                        .anyRequest().authenticated());
                """;
    }
}
