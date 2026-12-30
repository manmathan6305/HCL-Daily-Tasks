package com.hcl.jwt;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcl.jwt.jwt.JwtProperties;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class JwtAuthAndIdorTest {

    private static Path tempDbDir;

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) throws Exception {
        tempDbDir = Files.createTempDirectory("day38-jwt-test");
        String url = "jdbc:h2:file:" + tempDbDir.resolve("day38db").toAbsolutePath()
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        registry.add("spring.datasource.url", () -> url);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtProperties jwtProperties;

    @Test
    void loginRefreshLogout_andTamperedOrExpiredTokensRejected() throws Exception {
        // 1. Login as ananya.rao -> 5-min access token + refresh token
        String loginJson = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"ananya.rao","password":"Cust@123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresInSeconds").value(300))
                .andReturn().getResponse().getContentAsString();

        JsonNode tokens = objectMapper.readTree(loginJson);
        String accessToken = tokens.get("accessToken").asText();
        String refreshToken = tokens.get("refreshToken").asText();

        // 2. Valid access token succeeds on owned account
        mockMvc.perform(get("/api/v1/accounts/ACC10001")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("ACC10001"));

        // 3. Tampered token rejected -> 401
        String tampered = accessToken.substring(0, accessToken.length() - 4) + "XXXX";
        mockMvc.perform(get("/api/v1/accounts/ACC10001")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tampered))
                .andExpect(status().isUnauthorized());

        // 4. Expired token rejected -> 401
        String expiredToken = Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject("ananya.rao")
                .claim("type", "ACCESS")
                .claim("role", "CUSTOMER")
                .claim("customerId", "CUST001")
                .issuedAt(Date.from(Instant.now().minusSeconds(600)))
                .expiration(Date.from(Instant.now().minusSeconds(60)))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtProperties.secret())))
                .compact();
        mockMvc.perform(get("/api/v1/accounts/ACC10001")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized());

        // 5. Refresh issues new working access token & rotates old refresh token
        String refreshJson = mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"%s"}
                                """.formatted(refreshToken)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode refreshed = objectMapper.readTree(refreshJson);
        String newAccess = refreshed.get("accessToken").asText();
        String newRefresh = refreshed.get("refreshToken").asText();
        assertThat(newRefresh).isNotEqualTo(refreshToken);

        // Old refresh token cannot be reused -> 401
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"%s"}
                                """.formatted(refreshToken)))
                .andExpect(status().isUnauthorized());

        // 6. Logout revokes newAccess & newRefresh -> both rejected with 401
        mockMvc.perform(post("/api/v1/auth/logout")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + newAccess)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"%s"}
                                """.formatted(newRefresh)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/accounts/ACC10001")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + newAccess))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"%s"}
                                """.formatted(newRefresh)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void idorPrevention_customerBlockedFromOtherCustomerAccountsAndTransfers() throws Exception {
        String loginJson = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"ananya.rao","password":"Cust@123"}
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String cust1Token = objectMapper.readTree(loginJson).get("accessToken").asText();

        // CUST001 can read own customer portfolio & transfer from own ACC10001
        mockMvc.perform(get("/api/v1/customers/CUST001/accounts")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + cust1Token))
                .andExpect(status().isOk());

        // IDOR attempt 1: CUST001 tries reading CUST002's ACC10002 -> 403 Forbidden
        mockMvc.perform(get("/api/v1/accounts/ACC10002")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + cust1Token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        // IDOR attempt 2: CUST001 tries reading CUST002 portfolio -> 403 Forbidden
        mockMvc.perform(get("/api/v1/customers/CUST002/accounts")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + cust1Token))
                .andExpect(status().isForbidden());

        // IDOR attempt 3: CUST001 tries debiting ACC10002 -> 403 Forbidden
        mockMvc.perform(post("/api/v1/transfers")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + cust1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sourceAccount":"ACC10002","destinationAccount":"ACC10001","amount":1000.00}
                                """))
                .andExpect(status().isForbidden());

        // TELLER can access ACC10002 legitimately
        String tellerLogin = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"teller.kiran","password":"Teller@123"}
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String tellerToken = objectMapper.readTree(tellerLogin).get("accessToken").asText();

        mockMvc.perform(get("/api/v1/accounts/ACC10002")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tellerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value("CUST002"));
    }
}
