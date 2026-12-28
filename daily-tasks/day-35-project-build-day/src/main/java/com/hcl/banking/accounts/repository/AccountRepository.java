package com.hcl.banking.accounts.repository;

import com.hcl.banking.accounts.model.AccountEntity;
import com.hcl.banking.accounts.model.AccountStatus;
import com.hcl.banking.accounts.model.AccountType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<AccountEntity, String> {

    @Query(
            value = """
                    SELECT a FROM AccountEntity a
                    JOIN FETCH a.customer
                    JOIN FETCH a.branch
                    WHERE (:customerId IS NULL OR UPPER(a.customer.customerId) = UPPER(:customerId))
                      AND (:branchCode IS NULL OR UPPER(a.branch.branchCode) = UPPER(:branchCode))
                      AND (:accountType IS NULL OR a.accountType = :accountType)
                      AND (:status IS NULL OR a.status = :status)
                    """,
            countQuery = """
                    SELECT COUNT(a) FROM AccountEntity a
                    WHERE (:customerId IS NULL OR UPPER(a.customer.customerId) = UPPER(:customerId))
                      AND (:branchCode IS NULL OR UPPER(a.branch.branchCode) = UPPER(:branchCode))
                      AND (:accountType IS NULL OR a.accountType = :accountType)
                      AND (:status IS NULL OR a.status = :status)
                    """
    )
    Page<AccountEntity> searchAccountsPaged(
            @Param("customerId") String customerId,
            @Param("branchCode") String branchCode,
            @Param("accountType") AccountType accountType,
            @Param("status") AccountStatus status,
            Pageable pageable);

    @Query("SELECT a FROM AccountEntity a JOIN FETCH a.customer JOIN FETCH a.branch WHERE a.accountNumber = :accountNumber")
    Optional<AccountEntity> findWithDetailsByAccountNumber(@Param("accountNumber") String accountNumber);

    @Query("SELECT COALESCE(SUM(a.balance), 0) FROM AccountEntity a WHERE UPPER(a.customer.customerId) = UPPER(:customerId) AND a.status = 'ACTIVE'")
    BigDecimal sumActiveBalanceByCustomerId(@Param("customerId") String customerId);

    @Query("SELECT a.accountNumber FROM AccountEntity a WHERE a.accountNumber LIKE 'ACC%'")
    List<String> findAllAccPrefixedNumbers();
}
