package service;

import model.BankAccount;
import model.BankTransaction;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Day 23 Project Task: Smart Banking & Financial Ledger Stream Audit Service.
 * Logs and corrects 3 AI-generated stream pipelines for the banking project:
 *   1. Active portfolio balance grouped by Account Type (Side effects + missing ACTIVE filter + BigDecimal)
 *   2. Active account numbers grouped by Customer ID (Collectors.toMap duplicate-key crash)
 *   3. High-value DEBIT compliance alerts (Readability + null-returning block lambda + side-effect list)
 */
public class BankingStreamAuditService {

    // =========================================================================
    // PROJECT STREAM 1: Active Portfolio Balance by Account Type
    // =========================================================================

    /**
     * AI BUGGY VERSION:
     * 1. Mutates an external EnumMap inside .forEach() via side-effect.
     * 2. Omits ACTIVE status filter, leaking DORMANT and FROZEN balances into active totals.
     * 3. Uses double instead of BigDecimal for monetary aggregation.
     */
    public Map<BankAccount.Type, Double> buggyAiPortfolioByType(List<BankAccount> accounts) {
        Map<BankAccount.Type, Double> totals = new EnumMap<>(BankAccount.Type.class);
        accounts.stream()
                .forEach(acc -> totals.merge(
                        acc.accountType(),
                        acc.balance().doubleValue(),
                        Double::sum
                ));
        return totals;
    }

    /**
     * VERIFIED CORRECTED VERSION:
     * Filters BankAccount::isActive, aggregates exact BigDecimal balances with
     * Collectors.reducing, and returns an unmodifiable Map.
     */
    public Map<BankAccount.Type, BigDecimal> fixedActivePortfolioByType(List<BankAccount> accounts) {
        Objects.requireNonNull(accounts, "accounts must not be null");
        Map<BankAccount.Type, BigDecimal> grouped = accounts.stream()
                .filter(BankAccount::isActive)
                .collect(Collectors.groupingBy(
                        BankAccount::accountType,
                        Collectors.reducing(BigDecimal.ZERO, BankAccount::balance, BigDecimal::add)
                ));
        return Map.copyOf(grouped);
    }

    // =========================================================================
    // PROJECT STREAM 2: Customer Active Account Numbers Index
    // =========================================================================

    /**
     * AI BUGGY VERSION:
     * Uses Collectors.toMap(customerId, accountNumber) without handling customers
     * who hold multiple active accounts (e.g., CUST-B01 has ACC-B101 & ACC-B102).
     */
    public Map<String, String> buggyAiCustomerAccountLookup(List<BankAccount> accounts) {
        return accounts.stream()
                .filter(BankAccount::isActive)
                .collect(Collectors.toMap(
                        BankAccount::customerId,
                        BankAccount::accountNumber
                ));
    }

    /**
     * VERIFIED CORRECTED VERSION:
     * Groups active account numbers per customer into sorted unmodifiable lists
     * wrapped in an unmodifiable Map.
     */
    public Map<String, List<String>> fixedCustomerActiveAccounts(List<BankAccount> accounts) {
        Objects.requireNonNull(accounts, "accounts must not be null");
        Map<String, List<String>> grouped = accounts.stream()
                .filter(BankAccount::isActive)
                .collect(Collectors.groupingBy(
                        BankAccount::customerId,
                        Collectors.mapping(
                                BankAccount::accountNumber,
                                Collectors.collectingAndThen(
                                        Collectors.toList(),
                                        list -> list.stream().sorted().toList()
                                )
                        )
                ));
        return Map.copyOf(grouped);
    }

    // =========================================================================
    // PROJECT STREAM 3: High-Value Debit Compliance Alerts
    // =========================================================================

    /**
     * AI BUGGY VERSION:
     * Unreadable block lambda returning null for non-matching transactions and
     * mutating an external ArrayList during map() side-effect, leaving nulls and unsorted output.
     */
    public List<String> buggyAiComplianceAlerts(List<BankTransaction> transactions, BigDecimal threshold) {
        List<String> sideEffectLog = new ArrayList<>();
        return transactions.stream()
                .map(txn -> {
                    if (txn.txnType() == BankTransaction.TxnType.DEBIT) {
                        if (txn.amount().compareTo(threshold) >= 0) {
                            String msg = txn.formatComplianceAlert();
                            sideEffectLog.add(msg);
                            return msg;
                        } else {
                            return null;
                        }
                    } else {
                        return null;
                    }
                })
                .toList();
    }

    /**
     * VERIFIED CORRECTED VERSION:
     * Clean, composable filter -> sort -> map -> toList pipeline with zero nulls,
     * zero external mutation, and deterministic descending amount order.
     */
    public List<String> fixedComplianceAlerts(List<BankTransaction> transactions, BigDecimal threshold) {
        Objects.requireNonNull(transactions, "transactions must not be null");
        Objects.requireNonNull(threshold, "threshold must not be null");
        return transactions.stream()
                .filter(BankTransaction::isDebit)
                .filter(txn -> txn.amount().compareTo(threshold) >= 0)
                .sorted(Comparator.comparing(BankTransaction::amount).reversed()
                        .thenComparing(BankTransaction::transactionId))
                .map(BankTransaction::formatComplianceAlert)
                .toList();
    }
}
