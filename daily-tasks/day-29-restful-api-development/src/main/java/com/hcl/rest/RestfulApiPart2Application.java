package com.hcl.rest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Day 29: RESTful API Development — Part 2.
 * Demonstrates JSON/XML content negotiation, PATCH partial updates,
 * nested resources (/authors/{id}/books, /accounts/{accountNumber}/transactions),
 * and header-based API versioning.
 */
@SpringBootApplication
public class RestfulApiPart2Application {

    public static void main(String[] args) {
        SpringApplication.run(RestfulApiPart2Application.class, args);
    }
}
