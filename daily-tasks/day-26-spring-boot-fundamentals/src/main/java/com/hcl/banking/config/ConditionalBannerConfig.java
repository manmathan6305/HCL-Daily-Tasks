package com.hcl.banking.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Demonstrates Spring Boot conditional auto-configuration style beans
 * controlled via @ConditionalOnProperty.
 */
@Configuration
public class ConditionalBannerConfig {

    private static final Logger log = LoggerFactory.getLogger(ConditionalBannerConfig.class);

    @Bean
    @ConditionalOnProperty(prefix = "banking.service", name = "audit-log-enabled", havingValue = "true")
    public CommandLineRunner startupProfileLogger(BankingServiceProperties properties) {
        return args -> log.info(
                "banking-service started | env={} | dailyTransferLimit={} | otpExpirySeconds={} | supportEmail={}",
                properties.environmentName(),
                properties.dailyTransferLimit(),
                properties.otpExpirySeconds(),
                properties.supportEmail());
    }
}
