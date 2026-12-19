package com.hcl.validation.banking.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferResponse(
        String transferReference,
        String sourceAccountNumber,
        String destinationAccountNumber,
        BigDecimal amount,
        BigDecimal sourceBalanceAfter,
        BigDecimal destinationBalanceAfter,
        Instant timestamp,
        String remarks
) {
}
