package com.hcl.validation.banking.repository;

import com.hcl.validation.banking.model.TransactionEntity;
import com.hcl.validation.banking.model.TxnChannel;
import com.hcl.validation.banking.model.TxnType;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryTransactionRepository {

    private final Map<String, TransactionEntity> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(5002);

    public InMemoryTransactionRepository() {
        save(new TransactionEntity("TXN5001", "ACC10001", TxnType.CREDIT, TxnChannel.NEFT,
                new BigDecimal("25000.00"), new BigDecimal("125000.00"),
                Instant.parse("2026-12-10T09:15:00Z"), "Monthly salary credit"));
        save(new TransactionEntity("TXN5002", "ACC10002", TxnType.DEBIT, TxnChannel.IMPS,
                new BigDecimal("15000.00"), new BigDecimal("450000.00"),
                Instant.parse("2026-12-11T14:30:00Z"), "Vendor invoice payout"));
    }

    public String nextTransactionId() {
        return "TXN" + sequence.incrementAndGet();
    }

    public TransactionEntity save(TransactionEntity entity) {
        store.put(entity.getTransactionId(), entity);
        return entity;
    }

    public List<TransactionEntity> findByAccountNumber(String accountNumber) {
        return store.values().stream()
                .filter(txn -> txn.getAccountNumber().equalsIgnoreCase(accountNumber))
                .sorted(Comparator.comparing(TransactionEntity::getTxnTimestamp).reversed())
                .toList();
    }
}
