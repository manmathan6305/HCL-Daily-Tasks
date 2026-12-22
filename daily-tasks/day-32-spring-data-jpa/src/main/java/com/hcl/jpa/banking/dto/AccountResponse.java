package com.hcl.jpa.banking.dto;

import com.hcl.jpa.banking.model.AccountStatus;
import com.hcl.jpa.banking.model.AccountType;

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
