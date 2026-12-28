package com.hcl.banking.accounts.dto;

import com.hcl.banking.accounts.model.AccountStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Partial PATCH payload for updating branchCode and/or status")
public record PatchAccountRequest(
        @Schema(example = "BR002")
        @Pattern(regexp = "^BR\\d{3}$", message = "branchCode must match BR followed by 3 digits.") String branchCode,
        @Schema(example = "FROZEN")
        AccountStatus status
) {
}
