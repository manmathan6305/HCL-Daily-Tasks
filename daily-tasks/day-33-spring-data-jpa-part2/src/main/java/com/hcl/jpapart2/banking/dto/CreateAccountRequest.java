package com.hcl.jpapart2.banking.dto;

import com.hcl.jpapart2.banking.model.AccountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record CreateAccountRequest(
        @NotBlank @Pattern(regexp = "^CUST\\d{3,6}$") String customerId,
        @NotBlank @Pattern(regexp = "^BR\\d{3}$") String branchCode,
        @NotNull AccountType accountType,
        @NotNull @DecimalMin("0.00") @Digits(integer = 12, fraction = 2) BigDecimal initialDeposit,
        @NotBlank @Email String ownerEmail
) {
}
