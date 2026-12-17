package com.hcl.rest.banking.dto;

import com.hcl.rest.banking.model.AccountStatus;

public record PatchAccountStatusRequest(
        AccountStatus status
) {
}
