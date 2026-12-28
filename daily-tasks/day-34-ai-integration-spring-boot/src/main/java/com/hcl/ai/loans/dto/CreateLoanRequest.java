package com.hcl.ai.loans.dto;

import com.hcl.ai.loans.model.LoanType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record CreateLoanRequest(
        @NotBlank @Pattern(regexp = "^CUST\\d{3,6}$") String customerId,
        @NotBlank @Pattern(regexp = "^ACC\\d{5,}$") String disbursementAccountNumber,
        @NotNull LoanType loanType,
        @NotNull @DecimalMin("1000.00") @Digits(integer = 12, fraction = 2) BigDecimal principalAmount,
        @NotNull @DecimalMin("1.00") @DecimalMax("36.00") @Digits(integer = 3, fraction = 2) BigDecimal interestRate,
        @NotNull @Min(6) @Max(360) Integer tenureMonths
) {
}
