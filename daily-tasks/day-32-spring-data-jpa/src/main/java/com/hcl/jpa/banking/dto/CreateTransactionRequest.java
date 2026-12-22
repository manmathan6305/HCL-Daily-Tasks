package com.hcl.jpa.banking.dto;

import com.hcl.jpa.banking.model.TxnChannel;
import com.hcl.jpa.banking.model.TxnType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateTransactionRequest(
        @NotNull TxnType txnType,
        @NotNull TxnChannel channel,
        @NotNull @DecimalMin("0.01") @Digits(integer = 12, fraction = 2) BigDecimal amount,
        @NotBlank @Size(min = 3, max = 140) String description
) {
}
