package com.hcl.banking.accounts.dto;

import com.hcl.banking.accounts.model.AccountType;
import com.hcl.banking.accounts.validation.ValidAccountOpening;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

@Schema(description = "Request payload for opening a new Smart Banking account")
@ValidAccountOpening
public record CreateAccountRequest(
        @Schema(example = "CUST009", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Pattern(regexp = "^CUST\\d{3,6}$", message = "customerId must match CUST followed by 3 to 6 digits.") String customerId,
        @Schema(example = "BR001", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Pattern(regexp = "^BR\\d{3}$", message = "branchCode must match BR followed by 3 digits.") String branchCode,
        @Schema(example = "FD", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull AccountType accountType,
        @Schema(example = "25000.00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull @DecimalMin("0.00") @Digits(integer = 12, fraction = 2) BigDecimal initialDeposit,
        @Schema(example = "priya.iyer@hclbank.local", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Email String ownerEmail
) {
}
