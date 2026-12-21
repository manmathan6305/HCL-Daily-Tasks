package com.hcl.apidoc.banking.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Fund transfer confirmation response")
public record TransferResponse(
        @Schema(description = "Unique transfer reference", example = "TRF9001")
        String transferReference,

        @Schema(description = "Debited source account", example = "ACC10001")
        String sourceAccountNumber,

        @Schema(description = "Credited destination account", example = "ACC10003")
        String destinationAccountNumber,

        @Schema(description = "Transferred amount", example = "5000.00")
        BigDecimal amount,

        @Schema(description = "Source account balance after transfer", example = "120000.00")
        BigDecimal sourceBalanceAfter,

        @Schema(description = "Destination account balance after transfer", example = "87000.50")
        BigDecimal destinationBalanceAfter,

        @Schema(description = "UTC completion timestamp", example = "2026-12-21T04:05:00Z")
        Instant timestamp,

        @Schema(description = "Transfer remarks", example = "Monthly savings sweep")
        String remarks
) {
}
