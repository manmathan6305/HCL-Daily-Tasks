package com.hcl.apidoc.banking.dto;

import com.hcl.apidoc.banking.model.AccountStatus;
import com.hcl.apidoc.banking.model.AccountType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Full PUT replacement payload for an existing bank account")
public record UpdateAccountRequest(
        @Schema(description = "Home branch code", example = "BR002", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "branchCode is required.")
        @Pattern(regexp = "^BR\\d{3}$", message = "branchCode must match BR followed by 3 digits (e.g. BR001).")
        String branchCode,

        @Schema(description = "Account type", example = "SAVINGS", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "accountType is required.")
        AccountType accountType,

        @Schema(description = "Operational status", example = "ACTIVE", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "status is required.")
        AccountStatus status
) {
}
