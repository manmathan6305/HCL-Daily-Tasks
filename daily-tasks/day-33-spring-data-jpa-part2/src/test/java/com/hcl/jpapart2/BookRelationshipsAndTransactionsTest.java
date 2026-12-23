package com.hcl.jpapart2;

import com.hcl.jpapart2.books.dto.BookResponse;
import com.hcl.jpapart2.books.repository.BorrowAuditLogRepository;
import com.hcl.jpapart2.books.repository.BorrowRecordRepository;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class BookRelationshipsAndTransactionsTest {

    private static Path tempDbDir;

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) throws Exception {
        tempDbDir = Files.createTempDirectory("day33-books-test");
        String url = "jdbc:h2:file:" + tempDbDir.resolve("booksdb").toAbsolutePath()
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        registry.add("spring.datasource.url", () -> url);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityManagerFactory emf;

    @Autowired
    private BorrowRecordRepository borrowRecordRepository;

    @Autowired
    private BorrowAuditLogRepository auditLogRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fetchJoinAndPaginatedList_haveZeroNPlusOneQueries() throws Exception {
        Statistics stats = emf.unwrap(SessionFactory.class).getStatistics();
        stats.setStatisticsEnabled(true);

        // 1. Fetch join list: 1 SQL query total for all books + authors + categories
        stats.clear();
        mockMvc.perform(get("/api/v1/books/with-details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[0].authorName").value("Joshua Bloch"))
                .andExpect(jsonPath("$[0].categories", hasItem("Java")));
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1L);

        // 2. Paginated & sorted listing: at most 2 SQL statements (data query + count query), never 1 + N
        stats.clear();
        mockMvc.perform(get("/api/v1/books")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "title,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.content[0].title").value("Designing Data-Intensive Apps"));
        assertThat(stats.getPrepareStatementCount()).isLessThanOrEqualTo(2L);

        // 3. Author -> Books @OneToMany fetch join
        mockMvc.perform(get("/api/v1/authors/1/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Joshua Bloch"))
                .andExpect(jsonPath("$.books", hasSize(2)));
    }

    @Test
    void transactionalBorrow_commitsOnSuccess_andRollsBackOnFailureWhileKeepingRequiresNewAudit() throws Exception {
        // Successful borrow: availableCopies 4 -> 3
        mockMvc.perform(post("/api/v1/books/1/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "borrowerName": "Siddharth Rao", "simulateFailureAfterSave": false }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.remainingAvailableCopies").value(3));

        long recordsBeforeFailure = borrowRecordRepository.count();
        assertThat(recordsBeforeFailure).isEqualTo(1L);

        // Simulated downstream failure after decrement & insert -> rolls back BOTH!
        mockMvc.perform(post("/api/v1/books/1/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "borrowerName": "Meera Iyer", "simulateFailureAfterSave": true }
                                """))
                .andExpect(status().isUnprocessableEntity());

        // Verify book availableCopies remained 3 (rolled back) and borrow_records count did not increase
        mockMvc.perform(get("/api/v1/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableCopies").value(3));

        assertThat(borrowRecordRepository.count()).isEqualTo(recordsBeforeFailure);

        // Verify REQUIRES_NEW audit log recorded the ROLLED_BACK attempt independently
        assertThat(auditLogRepository.findByBookIdOrderByLoggedAtDesc(1L))
                .extracting("outcome")
                .contains("COMMITTED", "ROLLED_BACK");
    }

    @Test
    void optimisticLockingVersionConflict_returns409ProblemDetail() throws Exception {
        String initialJson = mockMvc.perform(get("/api/v1/books/1"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        BookResponse initial = objectMapper.readValue(initialJson, BookResponse.class);
        long initialVersion = initial.version();

        // Client A updates with matching expectedVersion -> succeeds and increments version
        mockMvc.perform(put("/api/v1/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Effective Java (Updated Edition)",
                                  "totalCopies": 6,
                                  "availableCopies": 4,
                                  "expectedVersion": %d
                                }
                                """.formatted(initialVersion)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(initialVersion + 1));

        // Client B submits stale expectedVersion -> 409 Conflict ProblemDetail
        mockMvc.perform(put("/api/v1/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Stale Client Overwrite",
                                  "totalCopies": 6,
                                  "availableCopies": 4,
                                  "expectedVersion": %d
                                }
                                """.formatted(initialVersion)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Concurrent Modification Conflict"));
    }
}
