package com.hcl.jpa.banking.dto;

import com.hcl.jpa.banking.validation.DistinctTransferAccounts;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@DistinctTransferAccounts
public record TransferRequest(
        @NotBlank @Pattern(regexp = "^ACC\\d{5,}$") String sourceAccountNumber,
        @NotBlank @Pattern(regexp = "^ACC\\d{5,}$") String destinationAccountNumber,
        @NotNull @DecimalMin("1.00") @Digits(integer = 12, fraction = 2) BigDecimal amount,
        @NotBlank @Size(min = 3, max = 140) String remarks
) {
}
