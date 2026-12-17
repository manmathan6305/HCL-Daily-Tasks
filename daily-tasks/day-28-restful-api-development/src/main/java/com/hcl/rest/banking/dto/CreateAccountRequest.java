package com.hcl.rest.banking.dto;

import com.hcl.rest.banking.model.AccountType;

import java.math.BigDecimal;

public record CreateAccountRequest(
        String customerId,
        String branchCode,
        AccountType accountType,
        BigDecimal initialDeposit
) {
}
