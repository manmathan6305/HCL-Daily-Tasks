package com.hcl.jpapart2.banking.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "account_transactions")
public class TransactionEntity {

    @Id
    @Column(name = "transaction_id", length = 25)
    private String transactionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_number", nullable = false)
    private AccountEntity account;

    @Enumerated(EnumType.STRING)
    @Column(name = "txn_type", nullable = false, length = 10)
    private TxnType txnType;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false, length = 15)
    private TxnChannel channel;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "balance_after", nullable = false, precision = 15, scale = 2)
    private BigDecimal balanceAfter;

    @Column(name = "txn_timestamp", nullable = false)
    private Instant txnTimestamp;

    @Column(name = "reference_code", length = 30)
    private String referenceCode;

    @Column(name = "description", nullable = false, length = 200)
    private String description;

    protected TransactionEntity() {
    }

    public TransactionEntity(
            String transactionId,
            AccountEntity account,
            TxnType txnType,
            TxnChannel channel,
            BigDecimal amount,
            BigDecimal balanceAfter,
            Instant txnTimestamp,
            String referenceCode,
            String description) {
        this.transactionId = transactionId;
        this.account = account;
        this.txnType = txnType;
        this.channel = channel;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.txnTimestamp = txnTimestamp;
        this.referenceCode = referenceCode;
        this.description = description;
    }

    public String getTransactionId() { return transactionId; }
    public AccountEntity getAccount() { return account; }
    public TxnType getTxnType() { return txnType; }
    public TxnChannel getChannel() { return channel; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getBalanceAfter() { return balanceAfter; }
    public Instant getTxnTimestamp() { return txnTimestamp; }
    public String getReferenceCode() { return referenceCode; }
    public String getDescription() { return description; }
}
