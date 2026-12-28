package com.hcl.ai;

import com.hcl.ai.loans.repository.LoanAccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class MemberAndLoanAiReviewTest {

    private static Path tempDbDir;

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) throws Exception {
        tempDbDir = Files.createTempDirectory("day34-ai-test");
        String url = "jdbc:h2:file:" + tempDbDir.resolve("day34db").toAbsolutePath()
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        registry.add("spring.datasource.url", () -> url);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LoanAccountRepository accountRepository;

    @Test
    void membersModule_fixesEntityExposurePaginationStatusCodesAndValidation() throws Exception {
        // Paginated GET returns DTO (internalNotes NOT exposed)
        mockMvc.perform(get("/api/v1/members").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].internalNotes").doesNotExist());

        // Invalid DTO triggers @Valid -> 400 ProblemDetail with fieldErrors (not 500)
        mockMvc.perform(post("/api/v1/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "memberCode": "BAD",
                                  "fullName": "A",
                                  "email": "not-email",
                                  "tier": "STUDENT"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("memberCode")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("email")));

        // Valid POST returns 201 Created + Location header (not 200)
        mockMvc.perform(post("/api/v1/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "memberCode": "MEM205",
                                  "fullName": "Vikram Joshi",
                                  "email": "vikram.j@library.local",
                                  "tier": "FACULTY"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/members/")));

        // DELETE returns 204 No Content (not 200), and missing ID returns 404 (not 500)
        mockMvc.perform(delete("/api/v1/members/1"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/members/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void loansModule2_fixesValidationPaginationAndTransactionalDisbursement() throws Exception {
        // Paginated GET /api/v1/loans and nested /api/v1/customers/{id}/loans
        mockMvc.perform(get("/api/v1/customers/CUST001/loans").param("page", "0").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].loanId").value("LN2001"));

        // Invalid loan application rejected by @Valid -> 400 ProblemDetail
        mockMvc.perform(post("/api/v1/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": "BAD",
                                  "disbursementAccountNumber": "ACC10001",
                                  "loanType": "PERSONAL",
                                  "principalAmount": 100.00,
                                  "interestRate": 9.50,
                                  "tenureMonths": 2
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("principalAmount")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("tenureMonths")));

        // Cannot disburse PENDING loan directly (must be APPROVED first -> 422)
        mockMvc.perform(patch("/api/v1/loans/LN2001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "status": "DISBURSED" }
                                """))
                .andExpect(status().isUnprocessableEntity());

        // Disburse APPROVED LN2002 (350000.00) -> atomically credits ACC10002 (450000.00 -> 800000.00)
        mockMvc.perform(patch("/api/v1/loans/LN2002")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "status": "DISBURSED" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DISBURSED"))
                .andExpect(jsonPath("$.accountBalanceAfter").value(800000.00));

        assertThat(accountRepository.findById("ACC10002").orElseThrow().getBalance())
                .isEqualByComparingTo("800000.00");
    }
}
