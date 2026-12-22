package com.hcl.jpa;

import com.hcl.jpa.banking.dto.CreateAccountRequest;
import com.hcl.jpa.banking.dto.TransferRequest;
import com.hcl.jpa.banking.model.AccountType;
import com.hcl.jpa.banking.repository.AccountRepository;
import com.hcl.jpa.banking.service.AccountService;
import com.hcl.jpa.books.dto.CreateBookRequest;
import com.hcl.jpa.books.repository.BookRepository;
import com.hcl.jpa.books.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies Flyway schema creation, Hibernate ddl-auto=validate, JPA persistence,
 * and genuine durability across full Spring Boot application restarts.
 */
class PersistenceAcrossRestartsTest {

    @Test
    void booksAndBankingDataPersistAcrossApplicationRestarts() throws Exception {
        Path tempDir = Files.createTempDirectory("day32-restart-test");
        String jdbcUrl = "jdbc:h2:file:" + tempDir.resolve("persistent-bank-db").toAbsolutePath()
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;AUTO_SERVER=FALSE";

        String createdAccountNumber;

        // Boot #1: Flyway migrates V1 & V2, Hibernate validates schema, new records are written
        try (ConfigurableApplicationContext ctx1 = SpringApplication.run(
                JpaPersistenceApplication.class,
                "--server.port=0",
                "--spring.datasource.url=" + jdbcUrl,
                "--spring.jpa.hibernate.ddl-auto=validate")) {

            BookService bookService = ctx1.getBean(BookService.class);
            AccountService accountService = ctx1.getBean(AccountService.class);

            var savedBook = bookService.create(new CreateBookRequest(
                    "978-0132350884",
                    "Clean Code",
                    "Robert C. Martin",
                    "Craftsmanship",
                    5,
                    5,
                    "clean@pearson.local",
                    LocalDate.of(2028, 10, 1)
            ));
            assertThat(savedBook.id()).isNotNull();

            var openedAccount = accountService.create(new CreateAccountRequest(
                    "CUST009",
                    "BR001",
                    AccountType.FD,
                    new BigDecimal("25000.00"),
                    "priya.iyer@hclbank.local"
            ));
            createdAccountNumber = openedAccount.accountNumber();

            var transfer = accountService.transfer(new TransferRequest(
                    "ACC10001",
                    createdAccountNumber,
                    new BigDecimal("5000.00"),
                    "Initial FD top-up"
            ));
            assertThat(transfer.sourceBalanceAfter()).isEqualByComparingTo("120000.00");
            assertThat(transfer.destinationBalanceAfter()).isEqualByComparingTo("30000.00");
        }

        // Boot #2: Fresh application context against the same database file proves persistence
        try (ConfigurableApplicationContext ctx2 = SpringApplication.run(
                JpaPersistenceApplication.class,
                "--server.port=0",
                "--spring.datasource.url=" + jdbcUrl,
                "--spring.jpa.hibernate.ddl-auto=validate")) {

            BookRepository bookRepo = ctx2.getBean(BookRepository.class);
            AccountRepository accountRepo = ctx2.getBean(AccountRepository.class);
            AccountService accountService = ctx2.getBean(AccountService.class);

            assertThat(bookRepo.findByAuthorContainingIgnoreCase("robert"))
                    .hasSize(1)
                    .first()
                    .extracting("isbn")
                    .isEqualTo("978-0132350884");

            var reloadedDest = accountRepo.findById(createdAccountNumber).orElseThrow();
            assertThat(reloadedDest.getBalance()).isEqualByComparingTo("30000.00");

            var reloadedSrc = accountRepo.findById("ACC10001").orElseThrow();
            assertThat(reloadedSrc.getBalance()).isEqualByComparingTo("120000.00");

            assertThat(accountService.listTransactions(createdAccountNumber, null, null))
                    .hasSize(1);
        }
    }
}
