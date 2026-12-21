package com.hcl.apidoc.banking.dto;

import com.hcl.apidoc.banking.model.TxnChannel;
import com.hcl.apidoc.banking.model.TxnType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Account ledger transaction response")
public record TransactionResponse(
        @Schema(description = "Unique transaction ID", example = "TXN5001")
        String transactionId,

        @Schema(description = "Account number", example = "ACC10001")
        String accountNumber,

        @Schema(description = "CREDIT or DEBIT", example = "CREDIT")
        TxnType txnType,

        @Schema(description = "Channel used", example = "NEFT")
        TxnChannel channel,

        @Schema(description = "Transaction amount", example = "25000.00")
        BigDecimal amount,

        @Schema(description = "Running balance after posting", example = "125000.00")
        BigDecimal balanceAfter,

        @Schema(description = "UTC posting timestamp", example = "2026-12-10T09:15:00Z")
        Instant txnTimestamp,

        @Schema(description = "Transaction narration", example = "Monthly salary credit")
        String description
) {
}
