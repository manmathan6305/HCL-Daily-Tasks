package com.hcl.jpapart2.banking.repository;

import com.hcl.jpapart2.banking.model.BranchEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BranchRepository extends JpaRepository<BranchEntity, String> {
}
