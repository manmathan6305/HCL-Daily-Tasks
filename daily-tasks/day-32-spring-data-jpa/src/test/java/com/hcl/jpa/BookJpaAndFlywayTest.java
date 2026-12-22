package com.hcl.jpa;

import com.hcl.jpa.books.repository.BookRepository;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BookJpaAndFlywayTest {

    private static Path tempDbDir;

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) throws Exception {
        tempDbDir = Files.createTempDirectory("day32-books-test");
        String url = "jdbc:h2:file:" + tempDbDir.resolve("booksdb").toAbsolutePath()
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        registry.add("spring.datasource.url", () -> url);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookRepository bookRepository;

    @Test
    void flywaySeededBooksAndDerivedAndQueryMethodsWork() throws Exception {
        assertThat(bookRepository.count()).isGreaterThanOrEqualTo(4L);

        // Derived query method: findByAuthorContainingIgnoreCase
        mockMvc.perform(get("/api/v1/books/by-author").param("author", "bloch"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Effective Java"));

        // JPQL @Query: searchBooks
        mockMvc.perform(get("/api/v1/books")
                        .param("title", "Architecture")
                        .param("category", "Spring"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].isbn").value("978-0000000026"));

        // Native @Query: findAvailableBooksNative
        mockMvc.perform(get("/api/v1/books/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(4))))
                .andExpect(jsonPath("$[*].available", hasItem(true)));
    }

    @Test
    void createBookPersistsInJpaRepositoryAndRejectsDuplicateIsbn() throws Exception {
        String payload = """
                {
                  "isbn": "978-0132350884",
                  "title": "Clean Code",
                  "author": "Robert C. Martin",
                  "category": "Software Engineering",
                  "totalCopies": 7,
                  "availableCopies": 5,
                  "publisherEmail": "books@pearson.local",
                  "nextAuditDate": "2028-06-01"
                }
                """;

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isbn").value("978-0132350884"));

        assertThat(bookRepository.findByAuthorContainingIgnoreCase("martin"))
                .hasSize(1)
                .first()
                .extracting("title")
                .isEqualTo("Clean Code");

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isConflict());
    }
}
