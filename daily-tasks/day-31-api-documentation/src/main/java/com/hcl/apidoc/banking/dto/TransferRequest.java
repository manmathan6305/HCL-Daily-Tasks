package com.hcl.apidoc.banking.dto;

import com.hcl.apidoc.banking.validation.DistinctTransferAccounts;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Request payload for an atomic inter-account fund transfer")
@DistinctTransferAccounts
public record TransferRequest(
        @Schema(description = "Source account number (ACC + >= 5 digits)", example = "ACC10001", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "sourceAccountNumber is required.")
        @Pattern(regexp = "^ACC\\d{5,}$", message = "sourceAccountNumber must match ACC followed by at least 5 digits.")
        String sourceAccountNumber,

        @Schema(description = "Destination account number (must differ from source)", example = "ACC10003", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "destinationAccountNumber is required.")
        @Pattern(regexp = "^ACC\\d{5,}$", message = "destinationAccountNumber must match ACC followed by at least 5 digits.")
        String destinationAccountNumber,

        @Schema(description = "Transfer amount (>= 1.00)", example = "5000.00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "amount is required.")
        @DecimalMin(value = "1.00", message = "Transfer amount must be at least 1.00.")
        @Digits(integer = 12, fraction = 2, message = "amount may have at most 12 integer and 2 fractional digits.")
        BigDecimal amount,

        @Schema(description = "Transfer remarks (3-140 chars)", example = "Monthly savings sweep", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "remarks is required.")
        @Size(min = 3, max = 140, message = "remarks must be between 3 and 140 characters.")
        String remarks
) {
}
