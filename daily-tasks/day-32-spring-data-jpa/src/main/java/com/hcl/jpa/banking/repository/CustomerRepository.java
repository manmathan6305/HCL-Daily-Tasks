package com.hcl.jpa.banking.repository;

import com.hcl.jpa.banking.model.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<CustomerEntity, String> {

    List<CustomerEntity> findByCityIgnoreCaseAndKycStatus(String city, String kycStatus);
}
