package com.hcl.validation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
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
class BookValidationAndErrorHandlingTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createBook_validPayload_returns201AndLocation() throws Exception {
        String body = """
                {
                  "isbn": "978-0134685991",
                  "title": "Effective Java",
                  "author": "Joshua Bloch",
                  "category": "Java",
                  "totalCopies": 5,
                  "availableCopies": 4,
                  "publisherEmail": "books@addisonwesley.com",
                  "nextAuditDate": "2028-05-01"
                }
                """;

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/books/")))
                .andExpect(jsonPath("$.isbn").value("978-0134685991"))
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    void createBook_invalidIsbnAndCrossFieldCopies_returns400ProblemDetailWithFieldErrors() throws Exception {
        String body = """
                {
                  "isbn": "978-0134685990",
                  "title": "A",
                  "author": "Joshua Bloch",
                  "category": "Java",
                  "totalCopies": 3,
                  "availableCopies": 5,
                  "publisherEmail": "not-an-email",
                  "nextAuditDate": "2020-01-01"
                }
                """;

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.type").value("https://api.hcl-banking.local/problems/validation-error"))
                .andExpect(jsonPath("$.fieldErrors", hasSize(greaterThanOrEqualTo(5))))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("isbn")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("title")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("availableCopies")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("publisherEmail")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("nextAuditDate")));
    }

    @Test
    void createBook_duplicateIsbn_returns409ConflictProblemDetail() throws Exception {
        String body = """
                {
                  "isbn": "978-0000000019",
                  "title": "Duplicate Book",
                  "author": "Test Author",
                  "category": "Java",
                  "totalCopies": 2,
                  "availableCopies": 1
                }
                """;

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Resource Conflict"));
    }

    @Test
    void pathAndQueryValidation_typeMismatchAndMalformedJson_neverReturn500() throws Exception {
        mockMvc.perform(get("/api/v1/books/-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("id")));

        mockMvc.perform(get("/api/v1/books/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid Parameter Type"))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("id"));

        mockMvc.perform(get("/api/v1/books").param("title", "a"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("title")));

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"isbn\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Malformed Request Body"));

        mockMvc.perform(get("/api/v1/books/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void patchBook_invalidCopyCountRule_returns400ProblemDetail() throws Exception {
        mockMvc.perform(patch("/api/v1/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "availableCopies": 99 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("availableCopies cannot exceed totalCopies."));
    }

    @Test
    void validationGroups_onCreateVsOnUpdate_enforcedCorrectly() throws Exception {
        // OnCreate rejects non-null id
        mockMvc.perform(post("/api/v1/books/groups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "id": 10, "isbn": "978-0134685991", "title": "Effective Java" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("id")));

        // OnCreate accepts null id
        mockMvc.perform(post("/api/v1/books/groups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "isbn": "978-0134685991", "title": "Effective Java" }
                                """))
                .andExpect(status().isOk());

        // OnUpdate requires non-null id
        mockMvc.perform(put("/api/v1/books/groups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "isbn": "978-0134685991", "title": "Effective Java" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("id")));

        // OnUpdate accepts positive id
        mockMvc.perform(put("/api/v1/books/groups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "id": 1, "isbn": "978-0134685991", "title": "Effective Java" }
                                """))
                .andExpect(status().isOk());
    }
}
