package com.hcl.apidoc.banking.mapper;

import com.hcl.apidoc.banking.dto.AccountResponse;
import com.hcl.apidoc.banking.dto.CreateAccountRequest;
import com.hcl.apidoc.banking.dto.TransactionResponse;
import com.hcl.apidoc.banking.model.AccountEntity;
import com.hcl.apidoc.banking.model.AccountStatus;
import com.hcl.apidoc.banking.model.TransactionEntity;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;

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
                request.ownerEmail().trim().toLowerCase(),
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
                entity.getOpenedDate(),
                entity.getOwnerEmail()
        );
    }

    public TransactionResponse toTransactionResponse(TransactionEntity entity) {
        return new TransactionResponse(
                entity.getTransactionId(),
                entity.getAccountNumber(),
                entity.getTxnType(),
                entity.getChannel(),
                entity.getAmount(),
                entity.getBalanceAfter(),
                entity.getTxnTimestamp(),
                entity.getDescription()
        );
    }
}
