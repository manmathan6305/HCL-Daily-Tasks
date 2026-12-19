package com.hcl.validation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class BankingValidationAndErrorHandlingTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createAccount_validFdAccount_returns201AndLocation() throws Exception {
        String body = """
                {
                  "customerId": "CUST009",
                  "branchCode": "BR001",
                  "accountType": "FD",
                  "initialDeposit": 25000.00,
                  "ownerEmail": "priya.iyer@hclbank.local"
                }
                """;

        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/accounts/ACC")))
                .andExpect(jsonPath("$.accountType").value("FD"))
                .andExpect(jsonPath("$.balance").value(25000.00));
    }

    @Test
    void createAccount_belowMinimumOpeningDepositAndBadPatterns_returns400ProblemDetail() throws Exception {
        String body = """
                {
                  "customerId": "BAD-CUST",
                  "branchCode": "B1",
                  "accountType": "FD",
                  "initialDeposit": 5000.00,
                  "ownerEmail": "invalid-email"
                }
                """;

        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("customerId")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("branchCode")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("initialDeposit")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("ownerEmail")));
    }

    @Test
    void getAccount_invalidAccountNumberPattern_returns400ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/accounts/INVALID99"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("accountNumber")));
    }

    @Test
    void getCustomerAccounts_invalidCustomerPattern_returns400ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/customers/X1/accounts"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("customerId")));
    }

    @Test
    void createAccount_invalidEnumValue_returns400MalformedJsonProblemDetail() throws Exception {
        String body = """
                {
                  "customerId": "CUST009",
                  "branchCode": "BR001",
                  "accountType": "CRYPTO_VAULT",
                  "initialDeposit": 1000.00,
                  "ownerEmail": "user@hclbank.local"
                }
                """;

        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Malformed Request Body"));
    }

    @Test
    void recordTransaction_dormantAccountAndOverdraft_return422ProblemDetail() throws Exception {
        // Dormant account ACC10004
        mockMvc.perform(post("/api/v1/accounts/ACC10004/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "txnType": "CREDIT",
                                  "channel": "UPI",
                                  "amount": 500.00,
                                  "description": "Deposit attempt"
                                }
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.title").value("Business Rule Violation"));

        // Overdraft on ACC10001 (balance 125000.00)
        mockMvc.perform(post("/api/v1/accounts/ACC10001/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "txnType": "DEBIT",
                                  "channel": "NEFT",
                                  "amount": 900000.00,
                                  "description": "Excessive debit"
                                }
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));
    }

    @Test
    void transfer_sameAccountRejectedByCustomValidator_validTransferSucceeds() throws Exception {
        mockMvc.perform(post("/api/v1/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sourceAccountNumber": "ACC10001",
                                  "destinationAccountNumber": "ACC10001",
                                  "amount": 1000.00,
                                  "remarks": "Self transfer"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("destinationAccountNumber")));

        mockMvc.perform(post("/api/v1/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sourceAccountNumber": "ACC10001",
                                  "destinationAccountNumber": "ACC10003",
                                  "amount": 5000.00,
                                  "remarks": "Monthly savings sweep"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sourceBalanceAfter").value(120000.00))
                .andExpect(jsonPath("$.destinationBalanceAfter").value(87000.50));
    }
}
