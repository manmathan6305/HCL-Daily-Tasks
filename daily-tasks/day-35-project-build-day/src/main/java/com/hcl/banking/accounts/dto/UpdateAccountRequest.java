package com.hcl.banking.accounts.dto;

import com.hcl.banking.accounts.model.AccountStatus;
import com.hcl.banking.accounts.model.AccountType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Full PUT replacement payload for an existing account")
public record UpdateAccountRequest(
        @Schema(example = "BR002", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Pattern(regexp = "^BR\\d{3}$", message = "branchCode must match BR followed by 3 digits.") String branchCode,
        @Schema(example = "SAVINGS", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull AccountType accountType,
        @Schema(example = "ACTIVE", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull AccountStatus status
) {
}
