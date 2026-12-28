package com.hcl.ai.loans.dto;

import com.hcl.ai.loans.model.LoanStatus;
import com.hcl.ai.loans.model.LoanType;

import java.math.BigDecimal;
import java.time.Instant;

public record LoanResponse(
        String loanId,
        String customerId,
        String customerName,
        String disbursementAccountNumber,
        BigDecimal accountBalanceAfter,
        LoanType loanType,
        BigDecimal principalAmount,
        BigDecimal interestRate,
        int tenureMonths,
        LoanStatus status,
        Instant createdAt
) {
}
