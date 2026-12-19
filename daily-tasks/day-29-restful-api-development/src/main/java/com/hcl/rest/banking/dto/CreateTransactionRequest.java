package com.hcl.rest.banking.dto;

import com.hcl.rest.banking.model.TxnChannel;
import com.hcl.rest.banking.model.TxnType;

import java.math.BigDecimal;

public record CreateTransactionRequest(
        TxnType txnType,
        TxnChannel channel,
        BigDecimal amount,
        String description
) {
}
