package com.hcl.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

import static org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO;

/**
 * Day 34: AI Integration (Spring Boot).
 * Hosts the reviewed & fixed Library Members CRUD module and Smart Banking Loans Module 2.
 */
@SpringBootApplication
@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)
public class AiIntegrationApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiIntegrationApplication.class, args);
    }
}
