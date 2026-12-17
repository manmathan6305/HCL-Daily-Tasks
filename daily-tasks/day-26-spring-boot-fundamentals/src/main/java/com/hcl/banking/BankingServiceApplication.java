package com.hcl.banking;

import com.hcl.banking.config.BankingServiceProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Entry point for Smart Banking domain service skeleton (Day 26).
 */
@SpringBootApplication
@EnableConfigurationProperties(BankingServiceProperties.class)
public class BankingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankingServiceApplication.class, args);
    }
}
