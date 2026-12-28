package com.hcl.banking.accounts.dto;

import com.hcl.banking.accounts.model.AccountStatus;
import com.hcl.banking.accounts.model.AccountType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Bank account summary representation")
public record AccountResponse(
        @Schema(example = "ACC10001") String accountNumber,
        @Schema(example = "CUST001") String customerId,
        @Schema(example = "Ananya Rao") String customerName,
        @Schema(example = "BR001") String branchCode,
        @Schema(example = "Mumbai Nariman Point") String branchName,
        @Schema(example = "SAVINGS") AccountType accountType,
        @Schema(example = "125000.00") BigDecimal balance,
        @Schema(example = "ACTIVE") AccountStatus status,
        @Schema(example = "2024-03-15") LocalDate openedDate,
        @Schema(example = "ananya.rao@hclbank.local") String ownerEmail,
        @Schema(example = "0") Long version
) {
}
