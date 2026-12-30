package com.hcl.security.banking;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountRepository extends JpaRepository<AccountEntity, String> {
    List<AccountEntity> findByCustomerIdIgnoreCase(String customerId);
}
