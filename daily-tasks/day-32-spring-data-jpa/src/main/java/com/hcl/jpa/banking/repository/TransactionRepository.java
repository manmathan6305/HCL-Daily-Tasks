package com.hcl.jpa.banking.repository;

import com.hcl.jpa.banking.model.TransactionEntity;
import com.hcl.jpa.banking.model.TxnChannel;
import com.hcl.jpa.banking.model.TxnType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TransactionRepository extends JpaRepository<TransactionEntity, String> {

    List<TransactionEntity> findByAccountNumberOrderByTxnTimestampDesc(String accountNumber);

    @Query("""
            SELECT t FROM TransactionEntity t
            WHERE UPPER(t.accountNumber) = UPPER(:accountNumber)
              AND (:txnType IS NULL OR t.txnType = :txnType)
              AND (:channel IS NULL OR t.channel = :channel)
            ORDER BY t.txnTimestamp DESC
            """)
    List<TransactionEntity> searchTransactions(
            @Param("accountNumber") String accountNumber,
            @Param("txnType") TxnType txnType,
            @Param("channel") TxnChannel channel);

    @Query("SELECT t.transactionId FROM TransactionEntity t WHERE t.transactionId LIKE 'TXN%'")
    List<String> findAllTxnPrefixedIds();
}
