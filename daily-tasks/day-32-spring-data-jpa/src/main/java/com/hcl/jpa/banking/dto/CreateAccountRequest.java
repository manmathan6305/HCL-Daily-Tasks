package com.hcl.jpa.banking.dto;

import com.hcl.jpa.banking.model.AccountType;
import com.hcl.jpa.banking.validation.ValidAccountOpening;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

@ValidAccountOpening
public record CreateAccountRequest(
        @NotBlank @Pattern(regexp = "^CUST\\d{3,6}$", message = "customerId must match CUST followed by 3 to 6 digits.") String customerId,
        @NotBlank @Pattern(regexp = "^BR\\d{3}$", message = "branchCode must match BR followed by 3 digits.") String branchCode,
        @NotNull AccountType accountType,
        @NotNull @DecimalMin("0.00") @Digits(integer = 12, fraction = 2) BigDecimal initialDeposit,
        @NotBlank @Email String ownerEmail
) {
}
