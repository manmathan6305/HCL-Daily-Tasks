package com.hcl.validation.banking.dto;

import com.hcl.validation.banking.model.TxnChannel;
import com.hcl.validation.banking.model.TxnType;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(
        String transactionId,
        String accountNumber,
        TxnType txnType,
        TxnChannel channel,
        BigDecimal amount,
        BigDecimal balanceAfter,
        Instant txnTimestamp,
        String description
) {
}
