package com.hcl.validation.banking.model;

import java.math.BigDecimal;
import java.time.Instant;

public class TransactionEntity {

    private final String transactionId;
    private final String accountNumber;
    private final TxnType txnType;
    private final TxnChannel channel;
    private final BigDecimal amount;
    private final BigDecimal balanceAfter;
    private final Instant txnTimestamp;
    private final String description;

    public TransactionEntity(
            String transactionId,
            String accountNumber,
            TxnType txnType,
            TxnChannel channel,
            BigDecimal amount,
            BigDecimal balanceAfter,
            Instant txnTimestamp,
            String description) {
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.txnType = txnType;
        this.channel = channel;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.txnTimestamp = txnTimestamp;
        this.description = description;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public TxnType getTxnType() {
        return txnType;
    }

    public TxnChannel getChannel() {
        return channel;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public Instant getTxnTimestamp() {
        return txnTimestamp;
    }

    public String getDescription() {
        return description;
    }
}
