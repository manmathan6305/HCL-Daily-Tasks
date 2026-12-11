package model;

import java.util.Objects;

/**
 * Immutable Java 21 record representing an order line item in the deterministic
 * hands-on stream verification dataset.
 */
public record OrderRecord(
        String orderId,
        String customerId,
        String category,
        String productName,
        int quantity,
        double unitPrice,
        OrderStatus status
) {
    public OrderRecord {
        Objects.requireNonNull(orderId, "orderId must not be null");
        Objects.requireNonNull(customerId, "customerId must not be null");
        Objects.requireNonNull(category, "category must not be null");
        Objects.requireNonNull(productName, "productName must not be null");
        Objects.requireNonNull(status, "status must not be null");
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive: " + quantity);
        }
        if (unitPrice < 0.0) {
            throw new IllegalArgumentException("unitPrice must be non-negative: " + unitPrice);
        }
    }

    public double lineTotal() {
        return quantity * unitPrice;
    }

    public boolean isDelivered() {
        return status == OrderStatus.DELIVERED;
    }
}
