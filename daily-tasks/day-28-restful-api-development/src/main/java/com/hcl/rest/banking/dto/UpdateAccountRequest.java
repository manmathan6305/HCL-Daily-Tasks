package com.hcl.rest.banking.dto;

import com.hcl.rest.banking.model.AccountStatus;
import com.hcl.rest.banking.model.AccountType;

public record UpdateAccountRequest(
        String branchCode,
        AccountType accountType,
        AccountStatus status
) {
}
