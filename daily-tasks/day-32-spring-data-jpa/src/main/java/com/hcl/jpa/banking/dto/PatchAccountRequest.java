package com.hcl.jpa.banking.dto;

import com.hcl.jpa.banking.model.AccountStatus;
import jakarta.validation.constraints.Pattern;

public record PatchAccountRequest(
        @Pattern(regexp = "^BR\\d{3}$", message = "branchCode must match BR followed by 3 digits.") String branchCode,
        AccountStatus status
) {
}
