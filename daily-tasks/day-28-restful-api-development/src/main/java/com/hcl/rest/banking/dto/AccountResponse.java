package com.hcl.rest.banking.dto;

import com.hcl.rest.banking.model.AccountStatus;
import com.hcl.rest.banking.model.AccountType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AccountResponse(
        String accountNumber,
        String customerId,
        String branchCode,
        AccountType accountType,
        BigDecimal balance,
        AccountStatus status,
        LocalDate openedDate
) {
}
