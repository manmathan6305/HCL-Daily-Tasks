package com.hcl.banking;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcl.banking.accounts.model.AccountEntity;
import com.hcl.banking.accounts.repository.AccountRepository;
import com.hcl.banking.accounts.repository.TransactionRepository;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class Service1MandateComplianceTest {

    private static Path tempDbDir;

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) throws Exception {
        tempDbDir = Files.createTempDirectory("day35-service1-test");
        String url = "jdbc:h2:file:" + tempDbDir.resolve("service1db").toAbsolutePath()
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        registry.add("spring.datasource.url", () -> url);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityManagerFactory emf;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private TransactionTemplate txTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void restCrudXmlNegotiationPatchAndPagination_zeroNPlusOne() throws Exception {
        Statistics stats = emf.unwrap(SessionFactory.class).getStatistics();
        stats.setStatisticsEnabled(true);
        stats.clear();

        // Paginated GET (VIA_DTO format) with JOIN FETCH -> <= 2 queries (data + count)
        mockMvc.perform(get("/api/v1/accounts")
                        .accept(MediaType.APPLICATION_JSON)
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "balance,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.page.totalElements").value(4))
                .andExpect(jsonPath("$.content[0].customerName").value("Rohit Mehta"));
        assertThat(stats.getPrepareStatementCount()).isLessThanOrEqualTo(2L);

        // XML content negotiation
        mockMvc.perform(get("/api/v1/accounts/ACC10001")
                        .accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(content().string(containsString("<accountNumber>ACC10001</accountNumber>")));

        // Partial PATCH updates branchCode while preserving status & balance
        mockMvc.perform(patch("/api/v1/accounts/ACC10001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                { "branchCode": "BR002" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.branchCode").value("BR002"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        // Delete zero-balance dormant account ACC10004 -> 204 No Content
        mockMvc.perform(delete("/api/v1/accounts/ACC10004"))
                .andExpect(status().isNoContent());
    }

    @Test
    void validationCustomConstraintsAndProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": "CUST009",
                                  "branchCode": "BR001",
                                  "accountType": "FD",
                                  "initialDeposit": 5000.00,
                                  "ownerEmail": "bad-email"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("initialDeposit")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("ownerEmail")));

        mockMvc.perform(post("/api/v1/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sourceAccountNumber": "ACC10001",
                                  "destinationAccountNumber": "ACC10001",
                                  "amount": 500.00,
                                  "remarks": "Self transfer"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("destinationAccountNumber")));
    }

    @Test
    void transactionalRollbackAndOptimisticLocking() throws Exception {
        long txnBefore = transactionRepository.count();

        mockMvc.perform(post("/api/v1/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sourceAccountNumber": "ACC10001",
                                  "destinationAccountNumber": "ACC10003",
                                  "amount": 10000.00,
                                  "remarks": "Rollback verification",
                                  "simulateCreditFailure": true
                                }
                                """))
                .andExpect(status().isUnprocessableEntity());

        assertThat(accountRepository.findById("ACC10001").orElseThrow().getBalance())
                .isEqualByComparingTo("125000.00");
        assertThat(transactionRepository.count()).isEqualTo(txnBefore);

        // Concurrent @Version conflict
        AccountEntity c1 = txTemplate.execute(s -> accountRepository.findById("ACC10001").orElseThrow());
        AccountEntity c2 = txTemplate.execute(s -> accountRepository.findById("ACC10001").orElseThrow());
        txTemplate.executeWithoutResult(s -> {
            c1.setBalance(new BigDecimal("124500.00"));
            accountRepository.saveAndFlush(c1);
        });
        assertThatThrownBy(() -> txTemplate.executeWithoutResult(s -> {
            c2.setBalance(new BigDecimal("120000.00"));
            accountRepository.saveAndFlush(c2);
        })).isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }

    @Test
    void openApiAndSwaggerUiAndActuatorHealth_accessibleAndExported() throws Exception {
        MvcResult res = mockMvc.perform(get("/v3/api-docs").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").value(org.hamcrest.Matchers.startsWith("3.0.")))
                .andExpect(jsonPath("$.paths['/api/v1/accounts']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/transfers']").exists())
                .andReturn();

        JsonNode root = objectMapper.readTree(res.getResponse().getContentAsString());
        Path out = Path.of("deliverables", "openapi.json");
        Files.createDirectories(out.getParent());
        Files.writeString(out, objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(root));

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Swagger UI")));

        mockMvc.perform(get("/actuator/health").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
