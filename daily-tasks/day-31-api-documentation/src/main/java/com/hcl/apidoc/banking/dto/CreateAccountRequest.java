package com.hcl.apidoc.banking.dto;

import com.hcl.apidoc.banking.model.AccountType;
import com.hcl.apidoc.banking.validation.ValidAccountOpening;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

@Schema(description = "Request payload to open a new Smart Banking account")
@ValidAccountOpening
public record CreateAccountRequest(
        @Schema(description = "Customer identifier (CUST + 3-6 digits)", example = "CUST009", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "customerId is required.")
        @Pattern(regexp = "^CUST\\d{3,6}$", message = "customerId must match CUST followed by 3 to 6 digits.")
        String customerId,

        @Schema(description = "Home branch code (BR + 3 digits)", example = "BR001", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "branchCode is required.")
        @Pattern(regexp = "^BR\\d{3}$", message = "branchCode must match BR followed by 3 digits (e.g. BR001).")
        String branchCode,

        @Schema(description = "Account product type (minimums: SAVINGS 500, CURRENT 5000, SALARY 0, FD 10000)", example = "FD", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "accountType is required.")
        AccountType accountType,

        @Schema(description = "Opening deposit amount", example = "25000.00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "initialDeposit is required.")
        @DecimalMin(value = "0.00", message = "initialDeposit cannot be negative.")
        @Digits(integer = 12, fraction = 2, message = "initialDeposit may have at most 12 integer and 2 fractional digits.")
        BigDecimal initialDeposit,

        @Schema(description = "Account holder notification email", example = "priya.iyer@hclbank.local", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "ownerEmail is required.")
        @Email(message = "ownerEmail must be a valid email address.")
        String ownerEmail
) {
}
