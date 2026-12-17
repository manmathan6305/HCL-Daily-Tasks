package com.hcl.rest.banking.mapper;

import com.hcl.rest.banking.dto.AccountResponse;
import com.hcl.rest.banking.dto.CreateAccountRequest;
import com.hcl.rest.banking.model.AccountEntity;
import com.hcl.rest.banking.model.AccountStatus;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Mapping layer translating between Smart Banking DTO records and AccountEntity.
 */
@Component
public class AccountMapper {

    public AccountEntity toEntity(String accountNumber, CreateAccountRequest request) {
        return new AccountEntity(
                accountNumber,
                request.customerId().trim().toUpperCase(),
                request.branchCode().trim().toUpperCase(),
                request.accountType(),
                request.initialDeposit(),
                AccountStatus.ACTIVE,
                LocalDate.now(),
                10,
                Instant.now()
        );
    }

    public AccountResponse toResponse(AccountEntity entity) {
        return new AccountResponse(
                entity.getAccountNumber(),
                entity.getCustomerId(),
                entity.getBranchCode(),
                entity.getAccountType(),
                entity.getBalance(),
                entity.getStatus(),
                entity.getOpenedDate()
        );
    }
}
