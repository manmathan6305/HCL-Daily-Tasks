package com.hcl.apidoc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Day 31: API Documentation (OpenAPI 3.0 / Swagger UI).
 * Documents the Books API and Smart Banking REST API with springdoc-openapi,
 * @Operation, @ApiResponse, @Schema, concrete request/error examples, and spec export.
 */
@SpringBootApplication
public class ApiDocumentationApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiDocumentationApplication.class, args);
    }
}
