package com.hcl.security;

import com.hcl.security.auth.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class SecurityRbacIntegrationTest {

    private static Path tempDbDir;

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) throws Exception {
        tempDbDir = Files.createTempDirectory("day37-sec-test");
        String url = "jdbc:h2:file:" + tempDbDir.resolve("day37db").toAbsolutePath()
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        registry.add("spring.datasource.url", () -> url);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void databaseUsersAreBCryptHashed_andUnauthenticatedRequestsReturn401Json() throws Exception {
        var reader = userRepository.findByUsernameIgnoreCase("reader").orElseThrow();
        assertThat(reader.getPasswordHash()).startsWith("$2");
        assertThat(passwordEncoder.matches("Reader@123", reader.getPasswordHash())).isTrue();

        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.title").value("Unauthorized"));

        mockMvc.perform(get("/api/v1/accounts").with(httpBasic("reader", "WrongPassword")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void booksApiRbac_userCanReadOnly_adminCanCreateAndDelete() throws Exception {
        // USER can GET books
        mockMvc.perform(get("/api/v1/books").with(httpBasic("reader", "Reader@123")))
                .andExpect(status().isOk());

        // USER cannot POST or DELETE books -> 403 JSON ProblemDetail
        mockMvc.perform(post("/api/v1/books")
                        .with(httpBasic("reader", "Reader@123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"isbn":"978-0132350884","title":"Clean Code","author":"Robert Martin","availableCopies":3}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.title").value("Forbidden"));

        // ADMIN can POST & DELETE books
        mockMvc.perform(post("/api/v1/books")
                        .with(httpBasic("librarian", "Admin@123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"isbn":"978-0132350884","title":"Clean Code","author":"Robert Martin","availableCopies":3}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/v1/books/1").with(httpBasic("librarian", "Admin@123")))
                .andExpect(status().isNoContent());
    }

    @Test
    void bankingRbac_customerTellerAdminRolesEnforcedExactly() throws Exception {
        // CUSTOMER can view customer accounts & initiate transfers, but NOT list all accounts or access /admin
        mockMvc.perform(get("/api/v1/customers/CUST001/accounts").with(httpBasic("ananya.rao", "Cust@123")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/accounts").with(httpBasic("ananya.rao", "Cust@123")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(get("/api/v1/admin/audit-summary").with(httpBasic("ananya.rao", "Cust@123")))
                .andExpect(status().isForbidden());

        // TELLER can list all accounts and open new accounts, but NOT delete accounts or access /admin
        mockMvc.perform(get("/api/v1/accounts").with(httpBasic("teller.kiran", "Teller@123")))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/v1/accounts/ACC10002").with(httpBasic("teller.kiran", "Teller@123")))
                .andExpect(status().isForbidden());

        // ADMIN can access /admin and delete accounts, and register users in auth-service
        mockMvc.perform(get("/api/v1/admin/audit-summary").with(httpBasic("bank.admin", "BankAdmin@123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAccounts").value(3));

        mockMvc.perform(post("/api/v1/auth/users")
                        .with(httpBasic("bank.admin", "BankAdmin@123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"rohit.mehta","password":"Cust@456","role":"CUSTOMER","customerId":"CUST002"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("rohit.mehta"));
    }
}
