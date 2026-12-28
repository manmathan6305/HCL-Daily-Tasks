package com.hcl.banking.accounts.dto;

import com.hcl.banking.accounts.model.TxnChannel;
import com.hcl.banking.accounts.model.TxnType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Payload to post a CREDIT or DEBIT ledger transaction")
public record CreateTransactionRequest(
        @Schema(example = "DEBIT", requiredMode = Schema.RequiredMode.REQUIRED) @NotNull TxnType txnType,
        @Schema(example = "UPI", requiredMode = Schema.RequiredMode.REQUIRED) @NotNull TxnChannel channel,
        @Schema(example = "2500.00", requiredMode = Schema.RequiredMode.REQUIRED) @NotNull @DecimalMin("0.01") @Digits(integer = 12, fraction = 2) BigDecimal amount,
        @Schema(example = "Utility bill payment", requiredMode = Schema.RequiredMode.REQUIRED) @NotBlank @Size(min = 3, max = 140) String description
) {
}
