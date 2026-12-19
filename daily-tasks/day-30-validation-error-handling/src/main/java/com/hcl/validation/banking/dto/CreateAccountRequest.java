package com.hcl.validation.banking.dto;

import com.hcl.validation.banking.model.AccountType;
import com.hcl.validation.banking.validation.ValidAccountOpening;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

@ValidAccountOpening
public record CreateAccountRequest(
        @NotBlank(message = "customerId is required.")
        @Pattern(regexp = "^CUST\\d{3,6}$", message = "customerId must match CUST followed by 3 to 6 digits.")
        String customerId,

        @NotBlank(message = "branchCode is required.")
        @Pattern(regexp = "^BR\\d{3}$", message = "branchCode must match BR followed by 3 digits (e.g. BR001).")
        String branchCode,

        @NotNull(message = "accountType is required.")
        AccountType accountType,

        @NotNull(message = "initialDeposit is required.")
        @DecimalMin(value = "0.00", message = "initialDeposit cannot be negative.")
        @Digits(integer = 12, fraction = 2, message = "initialDeposit may have at most 12 integer and 2 fractional digits.")
        BigDecimal initialDeposit,

        @NotBlank(message = "ownerEmail is required.")
        @Email(message = "ownerEmail must be a valid email address.")
        String ownerEmail
) {
}
