package com.hcl.jpapart2.banking.dto;

import com.hcl.jpapart2.banking.model.AccountStatus;
import com.hcl.jpapart2.banking.model.AccountType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AccountResponse(
        String accountNumber,
        String customerId,
        String customerName,
        String branchCode,
        String branchName,
        AccountType accountType,
        BigDecimal balance,
        AccountStatus status,
        LocalDate openedDate,
        Long version
) {
}
