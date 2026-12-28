package com.hcl.ai.loans.repository;

import com.hcl.ai.loans.model.LoanEntity;
import com.hcl.ai.loans.model.LoanStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<LoanEntity, String> {

    @Query(
            value = """
                    SELECT l FROM LoanEntity l
                    JOIN FETCH l.customer
                    JOIN FETCH l.disbursementAccount
                    WHERE (:customerId IS NULL OR UPPER(l.customer.customerId) = UPPER(:customerId))
                      AND (:status IS NULL OR l.status = :status)
                    """,
            countQuery = """
                    SELECT COUNT(l) FROM LoanEntity l
                    WHERE (:customerId IS NULL OR UPPER(l.customer.customerId) = UPPER(:customerId))
                      AND (:status IS NULL OR l.status = :status)
                    """
    )
    Page<LoanEntity> searchLoansPaged(
            @Param("customerId") String customerId,
            @Param("status") LoanStatus status,
            Pageable pageable);

    @Query("SELECT l FROM LoanEntity l JOIN FETCH l.customer JOIN FETCH l.disbursementAccount WHERE l.loanId = :loanId")
    Optional<LoanEntity> findWithDetailsByLoanId(@Param("loanId") String loanId);

    @Query("SELECT l.loanId FROM LoanEntity l WHERE l.loanId LIKE 'LN%'")
    List<String> findAllLnIds();
}
