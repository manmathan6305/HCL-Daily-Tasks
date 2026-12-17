package com.hcl.banking.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Safe configuration summary DTO returned by SystemConfigController.
 */
public record SystemConfigResponse(
        String serviceName,
        List<String> activeProfiles,
        String environmentName,
        BigDecimal dailyTransferLimit,
        int otpExpirySeconds,
        String supportEmail,
        boolean auditLogEnabled,
        int seededBranchCount
) {
}
