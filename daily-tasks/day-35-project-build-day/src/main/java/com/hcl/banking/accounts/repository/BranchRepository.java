package com.hcl.banking.accounts.repository;

import com.hcl.banking.accounts.model.BranchEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BranchRepository extends JpaRepository<BranchEntity, String> {
}
