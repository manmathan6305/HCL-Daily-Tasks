package model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Immutable Java 21 record representing a Smart Banking ledger transaction.
 */
public record BankTransaction(
        String transactionId,
        String accountNumber,
        TxnType txnType,
        BigDecimal amount,
        String description
) {
    public enum TxnType {
        CREDIT, DEBIT
    }

    public BankTransaction {
        Objects.requireNonNull(transactionId, "transactionId must not be null");
        Objects.requireNonNull(accountNumber, "accountNumber must not be null");
        Objects.requireNonNull(txnType, "txnType must not be null");
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(description, "description must not be null");
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be strictly positive: " + amount);
        }
    }

    public boolean isDebit() {
        return txnType == TxnType.DEBIT;
    }

    public String formatComplianceAlert() {
        return "%s | %s | DEBIT $%s (%s)".formatted(
                transactionId, accountNumber, amount.toPlainString(), description);
    }
}
