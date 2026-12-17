package com.hcl.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listAndFilterAccountsDoesNotLeakInternalRiskScore() throws Exception {
        mockMvc.perform(get("/api/v1/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].internalRiskScore").doesNotExist());

        mockMvc.perform(get("/api/v1/accounts")
                        .param("branchCode", "BR001")
                        .param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void createUpdatePatchAndDeleteAccountLifecycle() throws Exception {
        String createPayload = """
                {
                  "customerId": "CUST005",
                  "branchCode": "BR002",
                  "accountType": "SAVINGS",
                  "initialDeposit": 0.00
                }
                """;

        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/v1/accounts/ACC10005")))
                .andExpect(jsonPath("$.accountNumber").value("ACC10005"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        mockMvc.perform(put("/api/v1/accounts/ACC10005")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "branchCode": "BR001",
                                  "accountType": "SALARY",
                                  "status": "ACTIVE"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.branchCode").value("BR001"))
                .andExpect(jsonPath("$.accountType").value("SALARY"));

        mockMvc.perform(patch("/api/v1/accounts/ACC10005")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "status": "FROZEN" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FROZEN"));

        mockMvc.perform(delete("/api/v1/accounts/ACC10005"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/accounts/ACC10005"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsNegativeDepositWith422AndNonZeroDeleteWith409() throws Exception {
        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": "CUST009",
                                  "branchCode": "BR001",
                                  "accountType": "SAVINGS",
                                  "initialDeposit": -50.00
                                }
                                """))
                .andExpect(status().isUnprocessableEntity());

        mockMvc.perform(delete("/api/v1/accounts/ACC10001"))
                .andExpect(status().isConflict());
    }
}
