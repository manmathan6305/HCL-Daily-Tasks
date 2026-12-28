package com.hcl.ai.loans.repository;

import com.hcl.ai.loans.model.LoanCustomerRef;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanCustomerRepository extends JpaRepository<LoanCustomerRef, String> {
}
