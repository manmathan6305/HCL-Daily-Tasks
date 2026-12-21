package com.hcl.apidoc.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configures global OpenAPI 3.0 metadata, servers, and domain tags for Swagger UI.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI smartBankingAndLibraryOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("HCL Books & Smart Banking REST API")
                        .version("v1.0.0")
                        .description("""
                                Day 31 OpenAPI 3.0 specification covering:
                                - **Books API** (Hands-On Lab): CRUD, search filters, custom ISBN/copy-count validation, and validation groups.
                                - **Smart Banking API** (Project Module): Accounts, nested customer accounts, account ledger transactions, and atomic fund transfers.
                                - **RFC 7807 ProblemDetail**: Standardized `400`, `404`, `409`, and `422` error responses with `fieldErrors`.
                                """)
                        .contact(new Contact()
                                .name("HCL Java Full Stack Engineering Track")
                                .email("api-support@hcl-banking.local")
                                .url("https://api.hcl-banking.local/docs"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local Development Server"),
                        new Server().url("https://staging.hcl-banking.local").description("Staging Environment")))
                .tags(List.of(
                        new Tag().name("Books").description("School Library Books CRUD, filtering, and validation group endpoints"),
                        new Tag().name("Smart Banking - Accounts").description("Bank account lifecycle and nested ledger transactions"),
                        new Tag().name("Smart Banking - Customers").description("Customer-scoped account lookups"),
                        new Tag().name("Smart Banking - Transfers").description("Inter-account fund transfers with atomic balance updates")))
                .externalDocs(new ExternalDocumentation()
                        .description("Day 31 OpenAPI & Swagger Documentation Guide")
                        .url("https://swagger.io/specification/"));
    }
}
