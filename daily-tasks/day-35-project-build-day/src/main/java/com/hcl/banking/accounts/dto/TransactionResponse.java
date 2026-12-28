package com.hcl.banking.accounts.dto;

import com.hcl.banking.accounts.model.TxnChannel;
import com.hcl.banking.accounts.model.TxnType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Account ledger transaction representation")
public record TransactionResponse(
        @Schema(example = "TXN5001") String transactionId,
        @Schema(example = "ACC10001") String accountNumber,
        @Schema(example = "CREDIT") TxnType txnType,
        @Schema(example = "NEFT") TxnChannel channel,
        @Schema(example = "25000.00") BigDecimal amount,
        @Schema(example = "125000.00") BigDecimal balanceAfter,
        @Schema(example = "2026-12-10T09:15:00Z") Instant txnTimestamp,
        @Schema(example = "Monthly salary credit") String description
) {
}
