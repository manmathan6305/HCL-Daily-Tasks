package service;

import model.OrderRecord;
import model.OrderStatus;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Day 23 Hands-On Drill: 3 Copilot-Generated Stream Pipelines Audited & Corrected.
 * Demonstrates:
 *   1. Side Effects & External Mutation + Filter Defect
 *   2. Wrong Collector (Collectors.toMap without merge function + mutability)
 *   3. Readability, Misplaced distinct(), and peek() StringBuilder Side Effect
 */
public class OrderStreamValidationService {

    // =========================================================================
    // STREAM PIPELINE 1: Delivered Revenue by Category
    // =========================================================================

    /**
     * AI BUGGY VERSION:
     * 1. Mutates an external unsynchronized HashMap inside parallelStream().forEach() (side-effect & race condition).
     * 2. Filters `status != CANCELLED`, which silently leaks PENDING orders into DELIVERED revenue.
     */
    public Map<String, Double> buggyAiDeliveredRevenueByCategory(List<OrderRecord> orders) {
        Map<String, Double> revenueMap = new HashMap<>();
        orders.parallelStream()
                .filter(o -> o.status() != OrderStatus.CANCELLED)
                .forEach(o -> revenueMap.merge(o.category(), o.lineTotal(), Double::sum));
        return revenueMap;
    }

    /**
     * VERIFIED CORRECTED VERSION:
     * Pure, stateless reduction using Collectors.groupingBy + summingDouble
     * wrapped in an unmodifiable Map. Safe under both sequential and parallel streams.
     */
    public Map<String, Double> fixedDeliveredRevenueByCategory(List<OrderRecord> orders, boolean parallel) {
        Objects.requireNonNull(orders, "orders must not be null");
        var stream = parallel ? orders.parallelStream() : orders.stream();
        Map<String, Double> grouped = stream
                .filter(OrderRecord::isDelivered)
                .collect(Collectors.groupingBy(
                        OrderRecord::category,
                        Collectors.summingDouble(OrderRecord::lineTotal)
                ));
        return Map.copyOf(grouped);
    }

    // =========================================================================
    // STREAM PIPELINE 2: Customer Total Delivered Spend Index
    // =========================================================================

    /**
     * AI BUGGY VERSION:
     * Uses Collectors.toMap without a merge function; crashes with
     * IllegalStateException whenever a customer has >= 2 delivered orders.
     */
    public Map<String, Double> buggyAiSpendByCustomer(List<OrderRecord> orders) {
        return orders.stream()
                .filter(OrderRecord::isDelivered)
                .collect(Collectors.toMap(
                        OrderRecord::customerId,
                        OrderRecord::lineTotal
                ));
    }

    /**
     * VERIFIED CORRECTED VERSION:
     * Uses Collectors.toUnmodifiableMap with Double::sum merge function,
     * safely summing repeat customers and enforcing immutability.
     */
    public Map<String, Double> fixedSpendByCustomer(List<OrderRecord> orders) {
        Objects.requireNonNull(orders, "orders must not be null");
        return orders.stream()
                .filter(OrderRecord::isDelivered)
                .collect(Collectors.toUnmodifiableMap(
                        OrderRecord::customerId,
                        OrderRecord::lineTotal,
                        Double::sum
                ));
    }

    // =========================================================================
    // STREAM PIPELINE 3: High-Value Distinct Delivered Products Summary
    // =========================================================================

    /**
     * AI BUGGY VERSION:
     * 1. Side-effects an external StringBuilder inside peek() (leaves trailing comma, breaks on parallel/elision).
     * 2. Calls distinct() BEFORE map(productName), deduplicating by OrderRecord instead of productName.
     * 3. Omits sorting and uses an unreadable multi-line block lambda.
     */
    public String buggyAiHighValueProductList(List<OrderRecord> orders, double minLineTotal) {
        StringBuilder sb = new StringBuilder();
        orders.stream()
                .filter(o -> {
                    if (o.status() == OrderStatus.DELIVERED && o.lineTotal() >= minLineTotal) {
                        return true;
                    }
                    return false;
                })
                .distinct()
                .map(OrderRecord::productName)
                .peek(name -> {
                    if (name != null) {
                        sb.append(name).append(", ");
                    }
                })
                .toList();
        return sb.toString();
    }

    /**
     * VERIFIED CORRECTED VERSION:
     * Clean, readable declarative pipeline using method references, distinct() after map(),
     * deterministic alphabetical sorting, and Collectors.joining(", ").
     */
    public String fixedHighValueProductList(List<OrderRecord> orders, double minLineTotal) {
        Objects.requireNonNull(orders, "orders must not be null");
        return orders.stream()
                .filter(OrderRecord::isDelivered)
                .filter(order -> order.lineTotal() >= minLineTotal)
                .map(OrderRecord::productName)
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));
    }
}
