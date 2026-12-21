package com.hcl.apidoc;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiDocumentationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void openApiSpec_containsAllBooksAndBankingEndpointsWithExamplesAndErrors_andExportsJson() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").value(org.hamcrest.Matchers.startsWith("3.0.")))
                .andExpect(jsonPath("$.info.title").value("HCL Books & Smart Banking REST API"))
                .andExpect(jsonPath("$.tags[*].name", hasItem("Books")))
                .andExpect(jsonPath("$.tags[*].name", hasItem("Smart Banking - Accounts")))
                .andExpect(jsonPath("$.tags[*].name", hasItem("Smart Banking - Customers")))
                .andExpect(jsonPath("$.tags[*].name", hasItem("Smart Banking - Transfers")))
                .andExpect(jsonPath("$.paths['/api/v1/books'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/books'].post.responses['400']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/books'].post.responses['409']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/books/{id}'].get.responses['404']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/books/groups'].post.responses['200']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/accounts'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/accounts'].post.responses['400']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/accounts/{accountNumber}'].patch.responses['422']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/accounts/{accountNumber}/transactions'].post.responses['422']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/customers/{customerId}/accounts'].get.responses['200']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/transfers'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/transfers'].post.responses['400']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/transfers'].post.responses['422']").exists())
                .andReturn();

        String rawJson = result.getResponse().getContentAsString();
        JsonNode root = objectMapper.readTree(rawJson);
        assertThat(root.path("components").path("schemas").has("CreateBookRequest")).isTrue();
        assertThat(root.path("components").path("schemas").has("CreateAccountRequest")).isTrue();
        assertThat(root.path("components").path("schemas").has("TransferRequest")).isTrue();
        assertThat(root.path("components").path("schemas").has("ProblemDetail")).isTrue();

        Path exportPath = Path.of("deliverables", "openapi.json");
        Files.createDirectories(exportPath.getParent());
        Files.writeString(exportPath, objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(root));
        assertThat(Files.exists(exportPath)).isTrue();
    }

    @Test
    void swaggerUi_endpointsAreAccessible() throws Exception {
        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", containsString("swagger-ui/index.html")));

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Swagger UI")));
    }
}
