package com.hcl.jpa.banking.dto;

import com.hcl.jpa.banking.model.AccountStatus;
import com.hcl.jpa.banking.model.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record UpdateAccountRequest(
        @NotBlank @Pattern(regexp = "^BR\\d{3}$", message = "branchCode must match BR followed by 3 digits.") String branchCode,
        @NotNull AccountType accountType,
        @NotNull AccountStatus status
) {
}
