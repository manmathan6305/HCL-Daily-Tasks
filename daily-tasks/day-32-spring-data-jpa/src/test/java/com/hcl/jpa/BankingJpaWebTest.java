package com.hcl.jpa;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BankingJpaWebTest {

    private static Path tempDbDir;

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) throws Exception {
        tempDbDir = Files.createTempDirectory("day32-banking-test");
        String url = "jdbc:h2:file:" + tempDbDir.resolve("bankingdb").toAbsolutePath()
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        registry.add("spring.datasource.url", () -> url);
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void bankingJpaEndpoints_seedQueryTransferAndSummaryWork() throws Exception {
        mockMvc.perform(get("/api/v1/customers/CUST001/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/v1/customers/CUST001/accounts/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalActiveBalance").value(207000.50));

        mockMvc.perform(post("/api/v1/accounts/ACC10001/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "txnType": "DEBIT",
                                  "channel": "UPI",
                                  "amount": 5000.00,
                                  "description": "Utility bill payment"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.balanceAfter").value(120000.00));

        mockMvc.perform(get("/api/v1/accounts/ACC10001/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));

        mockMvc.perform(post("/api/v1/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sourceAccountNumber": "ACC10001",
                                  "destinationAccountNumber": "ACC10003",
                                  "amount": 10000.00,
                                  "remarks": "Savings sweep"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sourceBalanceAfter").value(110000.00))
                .andExpect(jsonPath("$.destinationBalanceAfter").value(92000.50));
    }
}
