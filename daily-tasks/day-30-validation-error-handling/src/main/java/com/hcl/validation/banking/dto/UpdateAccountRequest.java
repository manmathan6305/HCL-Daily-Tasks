package com.hcl.validation.banking.dto;

import com.hcl.validation.banking.model.AccountStatus;
import com.hcl.validation.banking.model.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record UpdateAccountRequest(
        @NotBlank(message = "branchCode is required.")
        @Pattern(regexp = "^BR\\d{3}$", message = "branchCode must match BR followed by 3 digits (e.g. BR001).")
        String branchCode,

        @NotNull(message = "accountType is required.")
        AccountType accountType,

        @NotNull(message = "status is required.")
        AccountStatus status
) {
}
