package com.hcl.validation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Day 30: Validation & Error Handling.
 * Demonstrates Bean Validation, custom validators (@ValidIsbn, @ValidAccountOpening,
 * @DistinctTransferAccounts), validation groups, @RestControllerAdvice, and RFC 7807 ProblemDetail.
 */
@SpringBootApplication
public class ValidationApplication {

    public static void main(String[] args) {
        SpringApplication.run(ValidationApplication.class, args);
    }
}
