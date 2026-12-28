package com.hcl.banking.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI service1OpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Smart Banking Service 1 — Accounts & Ledger API")
                        .version("v1.0.0")
                        .description("""
                                Consolidated Module 6 domain service featuring:
                                - JSON & XML content negotiation (`Accept` / `Content-Type`)
                                - Full REST lifecycle (`GET` paginated, `POST` 201+Location, `PUT`, partial `PATCH`, `DELETE` 204)
                                - Bean Validation & custom cross-field validators (`@ValidAccountOpening`, `@DistinctTransferAccounts`)
                                - RFC 7807 `ProblemDetail` (`400`, `404`, `409`, `422`)
                                - Spring Data JPA + Flyway + `@Transactional` + `@Version` optimistic locking
                                """)
                        .contact(new Contact().name("Smart Banking Engineering").email("service1@hcl-banking.local"))
                        .license(new License().name("Apache 2.0").url("https://www.apache.org/licenses/LICENSE-2.0")))
                .servers(List.of(new Server().url("http://localhost:8080").description("Local Service 1")))
                .tags(List.of(
                        new Tag().name("Accounts").description("Account lifecycle and nested ledger transactions"),
                        new Tag().name("Customers").description("Customer-scoped account portfolio endpoints"),
                        new Tag().name("Transfers").description("Atomic inter-account fund transfers")));
    }
}
