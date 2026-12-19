package com.hcl.validation.banking.dto;

import com.hcl.validation.banking.model.AccountStatus;
import com.hcl.validation.banking.model.AccountType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AccountResponse(
        String accountNumber,
        String customerId,
        String branchCode,
        AccountType accountType,
        BigDecimal balance,
        AccountStatus status,
        LocalDate openedDate,
        String ownerEmail
) {
}
