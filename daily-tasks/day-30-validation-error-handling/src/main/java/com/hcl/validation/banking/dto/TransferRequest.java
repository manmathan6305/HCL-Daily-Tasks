package com.hcl.validation.banking.dto;

import com.hcl.validation.banking.validation.DistinctTransferAccounts;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@DistinctTransferAccounts
public record TransferRequest(
        @NotBlank(message = "sourceAccountNumber is required.")
        @Pattern(regexp = "^ACC\\d{5,}$", message = "sourceAccountNumber must match ACC followed by at least 5 digits.")
        String sourceAccountNumber,

        @NotBlank(message = "destinationAccountNumber is required.")
        @Pattern(regexp = "^ACC\\d{5,}$", message = "destinationAccountNumber must match ACC followed by at least 5 digits.")
        String destinationAccountNumber,

        @NotNull(message = "amount is required.")
        @DecimalMin(value = "1.00", message = "Transfer amount must be at least 1.00.")
        @Digits(integer = 12, fraction = 2, message = "amount may have at most 12 integer and 2 fractional digits.")
        BigDecimal amount,

        @NotBlank(message = "remarks is required.")
        @Size(min = 3, max = 140, message = "remarks must be between 3 and 140 characters.")
        String remarks
) {
}
