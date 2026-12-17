package com.hcl.banking.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

/**
 * Externalized type-safe configuration settings bound from application-{profile}.yml.
 * Externalizes 5 settings under prefix "banking.service".
 */
@ConfigurationProperties(prefix = "banking.service")
public record BankingServiceProperties(
        String environmentName,
        BigDecimal dailyTransferLimit,
        int otpExpirySeconds,
        String supportEmail,
        boolean auditLogEnabled
) {
}
