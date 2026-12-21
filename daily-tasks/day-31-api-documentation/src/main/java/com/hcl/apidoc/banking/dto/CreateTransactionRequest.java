package com.hcl.apidoc.banking.dto;

import com.hcl.apidoc.banking.model.TxnChannel;
import com.hcl.apidoc.banking.model.TxnType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Request payload to post a CREDIT or DEBIT ledger entry on an account")
public record CreateTransactionRequest(
        @Schema(description = "Transaction direction", example = "DEBIT", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "txnType is required.")
        TxnType txnType,

        @Schema(description = "Payment channel", example = "UPI", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "channel is required.")
        TxnChannel channel,

        @Schema(description = "Positive monetary amount (>= 0.01)", example = "2500.00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "amount is required.")
        @DecimalMin(value = "0.01", message = "Transaction amount must be at least 0.01.")
        @Digits(integer = 12, fraction = 2, message = "amount may have at most 12 integer and 2 fractional digits.")
        BigDecimal amount,

        @Schema(description = "Transaction narration (3-140 chars)", example = "Utility bill payment", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "description is required.")
        @Size(min = 3, max = 140, message = "description must be between 3 and 140 characters.")
        String description
) {
}
