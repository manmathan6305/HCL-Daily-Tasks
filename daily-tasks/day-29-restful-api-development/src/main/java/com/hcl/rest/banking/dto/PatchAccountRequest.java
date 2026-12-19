package com.hcl.rest.banking.dto;

import com.hcl.rest.banking.model.AccountStatus;

/**
 * Partial update DTO for PATCH /api/v1/accounts/{accountNumber}.
 * Only non-null fields are applied; omitted fields remain unchanged.
 */
public record PatchAccountRequest(
        String branchCode,
        AccountStatus status
) {
}
