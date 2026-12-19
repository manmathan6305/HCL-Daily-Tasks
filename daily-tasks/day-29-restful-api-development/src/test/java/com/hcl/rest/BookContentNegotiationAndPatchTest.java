package com.hcl.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.xpath;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class BookContentNegotiationAndPatchTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void supportsJsonAndXmlContentNegotiationViaAcceptHeader() throws Exception {
        mockMvc.perform(get("/api/v1/books/1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title").value("Effective Java"))
                .andExpect(jsonPath("$.author").value("Joshua Bloch"));

        mockMvc.perform(get("/api/v1/books/1")
                        .accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/BookResponse/title").string("Effective Java"))
                .andExpect(xpath("/BookResponse/author").string("Joshua Bloch"));

        mockMvc.perform(get("/api/v1/books")
                        .accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(content().string(containsString("<List>")))
                .andExpect(content().string(containsString("<title>Effective Java</title>")));
    }

    @Test
    void patchUpdatesOnlyProvidedFieldsLeavingOthersIntact() throws Exception {
        mockMvc.perform(patch("/api/v1/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                { "availableCopies": 1 }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.isbn").value("978-0134685991"))
                .andExpect(jsonPath("$.title").value("Effective Java"))
                .andExpect(jsonPath("$.author").value("Joshua Bloch"))
                .andExpect(jsonPath("$.totalCopies").value(5))
                .andExpect(jsonPath("$.availableCopies").value(1))
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    void nestedAuthorBooksEndpointsAndHeaderVersioningWork() throws Exception {
        mockMvc.perform(get("/api/v1/authors/1/books")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].author").value("Joshua Bloch"));

        mockMvc.perform(post("/api/v1/authors/1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_XML)
                        .content("""
                                {
                                  "isbn": "978-0134685000",
                                  "title": "Java Concurrency Notes",
                                  "category": "Java",
                                  "totalCopies": 4,
                                  "availableCopies": 4
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/v1/books/6")))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/BookResponse/authorId").string("1"))
                .andExpect(xpath("/BookResponse/author").string("Joshua Bloch"));

        mockMvc.perform(get("/api/v1/authors/99/books"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/books/1")
                        .header("X-API-Version", "2")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.apiVersion").value("v2"))
                .andExpect(jsonPath("$.authorDetails.country").value("USA"))
                .andExpect(jsonPath("$.authorBooksUri").value("/api/v1/authors/1/books"));
    }
}
