package com.hcl.ai.loans.repository;

import com.hcl.ai.loans.model.LoanDisbursementAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanAccountRepository extends JpaRepository<LoanDisbursementAccount, String> {
}
