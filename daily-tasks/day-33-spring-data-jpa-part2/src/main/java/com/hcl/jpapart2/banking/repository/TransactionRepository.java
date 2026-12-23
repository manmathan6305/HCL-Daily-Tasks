package com.hcl.jpapart2.banking.repository;

import com.hcl.jpapart2.banking.model.TransactionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TransactionRepository extends JpaRepository<TransactionEntity, String> {

    Page<TransactionEntity> findByAccount_AccountNumber(String accountNumber, Pageable pageable);

    @Query("SELECT t.transactionId FROM TransactionEntity t WHERE t.transactionId LIKE 'TXN%'")
    List<String> findAllTxnPrefixedIds();
}
