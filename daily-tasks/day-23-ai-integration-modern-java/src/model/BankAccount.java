package model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Immutable Java 21 record representing a Smart Banking account.
 */
public record BankAccount(
        String accountNumber,
        String customerId,
        Type accountType,
        BigDecimal balance,
        Status status
) {
    public enum Type {
        SAVINGS, CURRENT, SALARY
    }

    public enum Status {
        ACTIVE, DORMANT, FROZEN, CLOSED
    }

    public BankAccount {
        Objects.requireNonNull(accountNumber, "accountNumber must not be null");
        Objects.requireNonNull(customerId, "customerId must not be null");
        Objects.requireNonNull(accountType, "accountType must not be null");
        Objects.requireNonNull(balance, "balance must not be null");
        Objects.requireNonNull(status, "status must not be null");
        if (balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("balance must not be negative: " + balance);
        }
    }

    public boolean isActive() {
        return status == Status.ACTIVE;
    }
}
