package com.hcl.jpapart2.banking.repository;

import com.hcl.jpapart2.banking.model.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<CustomerEntity, String> {
}
