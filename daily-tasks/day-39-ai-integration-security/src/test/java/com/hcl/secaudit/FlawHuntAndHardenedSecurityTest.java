package com.hcl.secaudit;

import com.hcl.secaudit.flawhunt.SecurityFlawScanner;
import com.hcl.secaudit.flawhunt.flawed.FlawedConfig1_BroadPermitAndCors;
import com.hcl.secaudit.flawhunt.flawed.FlawedConfig2_WeakJwtAndTokenLogging;
import com.hcl.secaudit.flawhunt.flawed.FlawedConfig3_NoOpPasswordAndIdor;
import com.hcl.secaudit.hardened.HardenedJwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FlawHuntAndHardenedSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private HardenedJwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void flawHunt_findsAll11PlantedFlawsAcrossThe3TrainerAiConfigs() {
        List<String> allFindings = new ArrayList<>();
        allFindings.addAll(SecurityFlawScanner.scanSnippet(FlawedConfig1_BroadPermitAndCors.aiGeneratedSnippet()));
        allFindings.addAll(SecurityFlawScanner.scanSnippet(FlawedConfig2_WeakJwtAndTokenLogging.aiGeneratedSnippet()));
        allFindings.addAll(SecurityFlawScanner.scanSnippet(FlawedConfig3_NoOpPasswordAndIdor.aiGeneratedSnippet()));

        assertThat(allFindings).containsExactlyInAnyOrder(
                "FLAW_BROAD_PERMIT_ALL",
                "FLAW_ACTUATOR_EXPOSED",
                "FLAW_CORS_WILDCARD_CREDENTIALS",
                "FLAW_CSRF_DISABLED_STATEFUL",
                "FLAW_HARDCODED_WEAK_SECRET",
                "FLAW_NO_JWT_EXPIRATION",
                "FLAW_TOKEN_IN_LOGS",
                "FLAW_MISSING_TOKEN_TYPE",
                "FLAW_PLAINTEXT_PASSWORD_ENCODER",
                "FLAW_MISSING_ENABLE_METHOD_SECURITY",
                "FLAW_MISSING_OWNERSHIP_IDOR"
        );
    }

    @Test
    void hardenedConfig_enforcesBCryptJwtTypeExpiryAdminIsolationAndAntiIdor() throws Exception {
        // BCrypt verified
        String hash = passwordEncoder.encode("Cust@123");
        assertThat(hash).startsWith("$2");
        assertThat(passwordEncoder.matches("Cust@123", hash)).isTrue();

        // /actuator/health is public, /actuator/env & /api/v1/admin/** require ADMIN
        mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
        mockMvc.perform(get("/actuator/env")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/audit")).andExpect(status().isUnauthorized());

        String custToken = jwtService.issueAccessToken("ananya.rao", "CUSTOMER", "CUST001");
        String refreshToken = jwtService.issueRefreshToken("ananya.rao", "CUSTOMER", "CUST001");
        String adminToken = jwtService.issueAccessToken("bank.admin", "ADMIN", null);

        // Refresh token cannot be used as Bearer access token -> 401
        mockMvc.perform(get("/api/v1/accounts/ACC10001")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + refreshToken))
                .andExpect(status().isUnauthorized());

        // Customer can access own ACC10001, blocked (403) on ACC10002 (IDOR) & admin/actuator
        mockMvc.perform(get("/api/v1/accounts/ACC10001")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + custToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/accounts/ACC10002")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + custToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/audit")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + custToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/actuator/env")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + custToken))
                .andExpect(status().isForbidden());

        // Admin allowed on /api/v1/admin/audit
        mockMvc.perform(get("/api/v1/admin/audit")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk());
    }
}
