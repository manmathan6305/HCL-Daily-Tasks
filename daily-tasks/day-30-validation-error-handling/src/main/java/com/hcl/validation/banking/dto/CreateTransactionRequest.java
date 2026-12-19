package com.hcl.validation.banking.dto;

import com.hcl.validation.banking.model.TxnChannel;
import com.hcl.validation.banking.model.TxnType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateTransactionRequest(
        @NotNull(message = "txnType is required.")
        TxnType txnType,

        @NotNull(message = "channel is required.")
        TxnChannel channel,

        @NotNull(message = "amount is required.")
        @DecimalMin(value = "0.01", message = "Transaction amount must be at least 0.01.")
        @Digits(integer = 12, fraction = 2, message = "amount may have at most 12 integer and 2 fractional digits.")
        BigDecimal amount,

        @NotBlank(message = "description is required.")
        @Size(min = 3, max = 140, message = "description must be between 3 and 140 characters.")
        String description
) {
}
