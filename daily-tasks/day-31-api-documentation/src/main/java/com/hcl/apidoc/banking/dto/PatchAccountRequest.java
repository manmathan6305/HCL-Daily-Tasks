package com.hcl.apidoc.banking.dto;

import com.hcl.apidoc.banking.model.AccountStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Partial PATCH payload for updating branchCode and/or status")
public record PatchAccountRequest(
        @Schema(description = "New branch code", example = "BR002")
        @Pattern(regexp = "^BR\\d{3}$", message = "branchCode must match BR followed by 3 digits (e.g. BR001).")
        String branchCode,

        @Schema(description = "New account status", example = "FROZEN")
        AccountStatus status
) {
}
