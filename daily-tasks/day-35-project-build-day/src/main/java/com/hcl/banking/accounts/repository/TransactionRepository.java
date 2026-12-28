package com.hcl.banking.accounts.repository;

import com.hcl.banking.accounts.model.TransactionEntity;
import com.hcl.banking.accounts.model.TxnChannel;
import com.hcl.banking.accounts.model.TxnType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TransactionRepository extends JpaRepository<TransactionEntity, String> {

    @Query("""
            SELECT t FROM TransactionEntity t
            WHERE UPPER(t.account.accountNumber) = UPPER(:accountNumber)
              AND (:txnType IS NULL OR t.txnType = :txnType)
              AND (:channel IS NULL OR t.channel = :channel)
            """)
    Page<TransactionEntity> searchTransactionsPaged(
            @Param("accountNumber") String accountNumber,
            @Param("txnType") TxnType txnType,
            @Param("channel") TxnChannel channel,
            Pageable pageable);

    @Query("SELECT t.transactionId FROM TransactionEntity t WHERE t.transactionId LIKE 'TXN%'")
    List<String> findAllTxnPrefixedIds();
}
