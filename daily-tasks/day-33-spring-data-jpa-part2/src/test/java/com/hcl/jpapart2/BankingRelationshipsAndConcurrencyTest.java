package com.hcl.jpapart2;

import com.hcl.jpapart2.banking.model.AccountEntity;
import com.hcl.jpapart2.banking.repository.AccountRepository;
import com.hcl.jpapart2.banking.repository.TransactionRepository;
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
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class BankingRelationshipsAndConcurrencyTest {

    private static Path tempDbDir;

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) throws Exception {
        tempDbDir = Files.createTempDirectory("day33-banking-test");
        String url = "jdbc:h2:file:" + tempDbDir.resolve("bankingdb").toAbsolutePath()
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

    @Test
    void paginatedAccountsList_usesJoinFetchWithZeroNPlusOne() throws Exception {
        Statistics stats = emf.unwrap(SessionFactory.class).getStatistics();
        stats.setStatisticsEnabled(true);
        stats.clear();

        mockMvc.perform(get("/api/v1/accounts")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "balance,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(4))
                .andExpect(jsonPath("$.content[0].accountNumber").value("ACC10002"))
                .andExpect(jsonPath("$.content[0].customerName").value("Rohit Mehta"))
                .andExpect(jsonPath("$.content[0].branchName").value("Mumbai Nariman Point"));

        assertThat(stats.getPrepareStatementCount()).isLessThanOrEqualTo(2L);

        mockMvc.perform(get("/api/v1/accounts/ACC10001/transactions")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
    }

    @Test
    void transferRollbackOnMidTransactionFailure_leavesSourceBalanceAndLedgerUnchanged() throws Exception {
        long txnCountBefore = transactionRepository.count();

        // Simulate failure AFTER debiting & flushing ACC10001 and inserting DEBIT txn
        mockMvc.perform(post("/api/v1/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sourceAccountNumber": "ACC10001",
                                  "destinationAccountNumber": "ACC10003",
                                  "amount": 10000.00,
                                  "remarks": "Simulated failure test",
                                  "simulateCreditFailure": true
                                }
                                """))
                .andExpect(status().isUnprocessableEntity());

        // Verify source balance rolled back to 125000.00, destination remained 82000.50, and txn count unchanged
        mockMvc.perform(get("/api/v1/accounts/ACC10001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(125000.00));

        mockMvc.perform(get("/api/v1/accounts/ACC10003"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(82000.50));

        assertThat(transactionRepository.count()).isEqualTo(txnCountBefore);
    }

    @Test
    void concurrentAccountUpdate_throwsOptimisticLockingFailure() {
        AccountEntity detachedCopy1 = txTemplate.execute(status ->
                accountRepository.findById("ACC10001").orElseThrow());
        AccountEntity detachedCopy2 = txTemplate.execute(status ->
                accountRepository.findById("ACC10001").orElseThrow());

        assertThat(detachedCopy1).isNotNull();
        assertThat(detachedCopy2).isNotNull();

        // Transaction 1 succeeds and increments @Version
        txTemplate.executeWithoutResult(status -> {
            detachedCopy1.setBalance(new BigDecimal("124000.00"));
            accountRepository.saveAndFlush(detachedCopy1);
        });

        // Transaction 2 attempts to save stale version -> ObjectOptimisticLockingFailureException
        assertThatThrownBy(() -> txTemplate.executeWithoutResult(status -> {
            detachedCopy2.setBalance(new BigDecimal("120000.00"));
            accountRepository.saveAndFlush(detachedCopy2);
        })).isInstanceOf(ObjectOptimisticLockingFailureException.class);

        AccountEntity finalState = accountRepository.findById("ACC10001").orElseThrow();
        assertThat(finalState.getBalance()).isEqualByComparingTo("124000.00");
        assertThat(finalState.getVersion()).isEqualTo(1L);
    }
}
