package com.hcl.banking.accounts.repository;

import com.hcl.banking.accounts.model.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<CustomerEntity, String> {
}
