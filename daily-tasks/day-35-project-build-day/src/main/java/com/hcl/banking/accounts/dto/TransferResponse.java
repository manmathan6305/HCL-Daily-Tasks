package com.hcl.banking.accounts.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Fund transfer confirmation representation")
public record TransferResponse(
        @Schema(example = "TRF-9A1B2C3D") String transferReference,
        @Schema(example = "ACC10001") String sourceAccountNumber,
        @Schema(example = "ACC10003") String destinationAccountNumber,
        @Schema(example = "5000.00") BigDecimal amount,
        @Schema(example = "120000.00") BigDecimal sourceBalanceAfter,
        @Schema(example = "87000.50") BigDecimal destinationBalanceAfter,
        @Schema(example = "2026-12-28T08:05:00Z") Instant timestamp,
        @Schema(example = "Monthly savings sweep") String remarks
) {
}
