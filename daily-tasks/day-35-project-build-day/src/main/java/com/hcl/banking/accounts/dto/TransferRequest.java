package com.hcl.banking.accounts.dto;

import com.hcl.banking.accounts.validation.DistinctTransferAccounts;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Atomic inter-account fund transfer request")
@DistinctTransferAccounts
public record TransferRequest(
        @Schema(example = "ACC10001", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Pattern(regexp = "^ACC\\d{5,}$") String sourceAccountNumber,
        @Schema(example = "ACC10003", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Pattern(regexp = "^ACC\\d{5,}$") String destinationAccountNumber,
        @Schema(example = "5000.00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull @DecimalMin("1.00") @Digits(integer = 12, fraction = 2) BigDecimal amount,
        @Schema(example = "Monthly savings sweep", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Size(min = 3, max = 140) String remarks,
        @Schema(example = "false")
        boolean simulateCreditFailure
) {
}
