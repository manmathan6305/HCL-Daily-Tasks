package com.hcl.validation.banking.repository;

import com.hcl.validation.banking.model.AccountEntity;
import com.hcl.validation.banking.model.AccountStatus;
import com.hcl.validation.banking.model.AccountType;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Repository
public class InMemoryAccountRepository {

    private final Map<String, AccountEntity> store = new ConcurrentHashMap<>();
    private final AtomicInteger sequence = new AtomicInteger(10004);

    public InMemoryAccountRepository() {
        save(new AccountEntity("ACC10001", "CUST001", "BR001", AccountType.SAVINGS,
                new BigDecimal("125000.00"), AccountStatus.ACTIVE, LocalDate.of(2024, 3, 15),
                "ananya.rao@hclbank.local", Instant.now()));
        save(new AccountEntity("ACC10002", "CUST002", "BR001", AccountType.CURRENT,
                new BigDecimal("450000.00"), AccountStatus.ACTIVE, LocalDate.of(2024, 6, 1),
                "rohit.mehta@hclbank.local", Instant.now()));
        save(new AccountEntity("ACC10003", "CUST001", "BR002", AccountType.SALARY,
                new BigDecimal("82000.50"), AccountStatus.ACTIVE, LocalDate.of(2025, 1, 10),
                "ananya.rao@hclbank.local", Instant.now()));
        save(new AccountEntity("ACC10004", "CUST004", "BR003", AccountType.SAVINGS,
                new BigDecimal("0.00"), AccountStatus.DORMANT, LocalDate.of(2023, 11, 20),
                "kavya.nair@hclbank.local", Instant.now()));
    }

    public String nextAccountNumber() {
        return "ACC" + sequence.incrementAndGet();
    }

    public AccountEntity save(AccountEntity entity) {
        store.put(entity.getAccountNumber(), entity);
        return entity;
    }

    public Optional<AccountEntity> findByAccountNumber(String accountNumber) {
        return Optional.ofNullable(store.get(accountNumber));
    }

    public List<AccountEntity> findByCustomerId(String customerId) {
        return store.values().stream()
                .filter(acc -> acc.getCustomerId().equalsIgnoreCase(customerId))
                .sorted(Comparator.comparing(AccountEntity::getAccountNumber))
                .toList();
    }

    public List<AccountEntity> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(AccountEntity::getAccountNumber))
                .toList();
    }

    public boolean deleteByAccountNumber(String accountNumber) {
        return store.remove(accountNumber) != null;
    }
}
