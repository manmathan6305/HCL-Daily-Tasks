package com.hcl.jpapart2;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Day 33: Spring Data JPA — Part 2.
 * Demonstrates @OneToMany/@ManyToOne/@ManyToMany, N+1 prevention via JOIN FETCH,
 * Pageable/Sort pagination, @Transactional rollback & propagation, and @Version optimistic locking.
 */
@SpringBootApplication
public class JpaPart2Application {

    public static void main(String[] args) {
        SpringApplication.run(JpaPart2Application.class, args);
    }
}
