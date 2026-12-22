package com.hcl.jpa.banking.repository;

import com.hcl.jpa.banking.model.BranchEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BranchRepository extends JpaRepository<BranchEntity, String> {

    List<BranchEntity> findByRegionIgnoreCase(String region);
}
