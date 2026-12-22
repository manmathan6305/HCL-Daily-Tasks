package com.hcl.jpa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Day 32: Spring Data JPA — Part 1.
 * Replaces in-memory storage with JPA @Entity models, JpaRepository interfaces,
 * derived query methods, @Query (JPQL & native SQL), and Flyway schema migrations.
 */
@SpringBootApplication
public class JpaPersistenceApplication {

    public static void main(String[] args) {
        SpringApplication.run(JpaPersistenceApplication.class, args);
    }
}
