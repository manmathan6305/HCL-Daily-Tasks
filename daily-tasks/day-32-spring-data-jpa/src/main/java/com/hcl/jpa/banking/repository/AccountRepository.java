package com.hcl.jpa.banking.repository;

import com.hcl.jpa.banking.model.AccountEntity;
import com.hcl.jpa.banking.model.AccountStatus;
import com.hcl.jpa.banking.model.AccountType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface AccountRepository extends JpaRepository<AccountEntity, String> {

    List<AccountEntity> findByCustomerIdIgnoreCaseOrderByAccountNumberAsc(String customerId);

    List<AccountEntity> findByCustomerIdIgnoreCaseAndStatusOrderByAccountNumberAsc(String customerId, AccountStatus status);

    @Query("""
            SELECT a FROM AccountEntity a
            WHERE (:customerId IS NULL OR UPPER(a.customerId) = UPPER(:customerId))
              AND (:branchCode IS NULL OR UPPER(a.branchCode) = UPPER(:branchCode))
              AND (:accountType IS NULL OR a.accountType = :accountType)
              AND (:status IS NULL OR a.status = :status)
            ORDER BY a.accountNumber ASC
            """)
    List<AccountEntity> searchAccounts(
            @Param("customerId") String customerId,
            @Param("branchCode") String branchCode,
            @Param("accountType") AccountType accountType,
            @Param("status") AccountStatus status);

    @Query("SELECT COALESCE(SUM(a.balance), 0) FROM AccountEntity a WHERE UPPER(a.customerId) = UPPER(:customerId) AND a.status = 'ACTIVE'")
    BigDecimal sumActiveBalanceByCustomerId(@Param("customerId") String customerId);

    @Query("SELECT a.accountNumber FROM AccountEntity a WHERE a.accountNumber LIKE 'ACC%'")
    List<String> findAllAccPrefixedNumbers();
}
