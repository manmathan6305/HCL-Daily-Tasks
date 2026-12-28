package com.hcl.banking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

import static org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO;

/**
 * Day 35: Project Build Day — Service 1 (Smart Banking Accounts Service).
 * Consolidates Module 6: REST (JSON/XML, PUT/PATCH, nested resources),
 * Bean Validation + custom validators, RFC 7807 ProblemDetail, OpenAPI 3.0 / Swagger,
 * and Spring Data JPA + Flyway + @Transactional + @Version optimistic locking.
 */
@SpringBootApplication
@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)
public class SmartBankingService1Application {

    public static void main(String[] args) {
        SpringApplication.run(SmartBankingService1Application.class, args);
    }
}
