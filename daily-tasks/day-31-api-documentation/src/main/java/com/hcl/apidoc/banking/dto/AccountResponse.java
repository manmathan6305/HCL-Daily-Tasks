package com.hcl.apidoc.banking.dto;

import com.hcl.apidoc.banking.model.AccountStatus;
import com.hcl.apidoc.banking.model.AccountType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Bank account summary response")
public record AccountResponse(
        @Schema(description = "Unique account number", example = "ACC10001")
        String accountNumber,

        @Schema(description = "Owning customer ID", example = "CUST001")
        String customerId,

        @Schema(description = "Home branch code", example = "BR001")
        String branchCode,

        @Schema(description = "Account product type", example = "SAVINGS")
        AccountType accountType,

        @Schema(description = "Current ledger balance", example = "125000.00")
        BigDecimal balance,

        @Schema(description = "Operational status", example = "ACTIVE")
        AccountStatus status,

        @Schema(description = "Account opening date", example = "2024-03-15")
        LocalDate openedDate,

        @Schema(description = "Registered owner email", example = "ananya.rao@hclbank.local")
        String ownerEmail
) {
}
