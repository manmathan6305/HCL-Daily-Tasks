package com.hcl.validation.banking.dto;

import com.hcl.validation.banking.model.AccountStatus;
import jakarta.validation.constraints.Pattern;

public record PatchAccountRequest(
        @Pattern(regexp = "^BR\\d{3}$", message = "branchCode must match BR followed by 3 digits (e.g. BR001).")
        String branchCode,

        AccountStatus status
) {
}
