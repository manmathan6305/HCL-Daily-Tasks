package com.hcl.jpapart2.banking.dto;

import com.hcl.jpapart2.banking.model.TxnChannel;
import com.hcl.jpapart2.banking.model.TxnType;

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
