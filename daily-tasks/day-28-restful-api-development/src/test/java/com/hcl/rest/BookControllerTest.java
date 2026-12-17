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
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listAndSearchBooksWithQueryParams() throws Exception {
        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].internalCatalogNotes").doesNotExist());

        mockMvc.perform(get("/api/v1/books")
                        .param("author", "Joshua")
                        .param("available", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Effective Java"));
    }

    @Test
    void createBookReturns201AndLocationHeaderThenSupportsGetPutPatchDelete() throws Exception {
        String createPayload = """
                {
                  "isbn": "978-0134757599",
                  "title": "Refactoring",
                  "author": "Martin Fowler",
                  "category": "Architecture",
                  "totalCopies": 5,
                  "availableCopies": 5
                }
                """;

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/v1/books/5")))
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.available").value(true));

        mockMvc.perform(get("/api/v1/books/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Refactoring"));

        String putPayload = """
                {
                  "isbn": "978-0134757599",
                  "title": "Refactoring (2nd Edition)",
                  "author": "Martin Fowler",
                  "category": "Architecture",
                  "totalCopies": 6,
                  "availableCopies": 4
                }
                """;

        mockMvc.perform(put("/api/v1/books/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(putPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Refactoring (2nd Edition)"))
                .andExpect(jsonPath("$.totalCopies").value(6));

        mockMvc.perform(patch("/api/v1/books/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "availableCopies": 0 }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false));

        mockMvc.perform(delete("/api/v1/books/5"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/books/5"))
                .andExpect(status().isNotFound());
    }

    @Test
    void returns409OnDuplicateIsbnAnd422OnInvalidCopyInvariant() throws Exception {
        String duplicateIsbn = """
                {
                  "isbn": "978-0134685991",
                  "title": "Duplicate Effective Java",
                  "author": "Joshua Bloch",
                  "category": "Java",
                  "totalCopies": 2,
                  "availableCopies": 1
                }
                """;

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateIsbn))
                .andExpect(status().isConflict());

        String invalidCopies = """
                {
                  "isbn": "978-0000000001",
                  "title": "Impossible Copies",
                  "author": "Tester",
                  "category": "Java",
                  "totalCopies": 2,
                  "availableCopies": 5
                }
                """;

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidCopies))
                .andExpect(status().isUnprocessableEntity());
    }
}
