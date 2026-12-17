package com.hcl.rest.banking.service;

import com.hcl.rest.banking.dto.AccountResponse;
import com.hcl.rest.banking.dto.CreateAccountRequest;
import com.hcl.rest.banking.dto.PatchAccountStatusRequest;
import com.hcl.rest.banking.dto.UpdateAccountRequest;
import com.hcl.rest.banking.mapper.AccountMapper;
import com.hcl.rest.banking.model.AccountEntity;
import com.hcl.rest.banking.model.AccountStatus;
import com.hcl.rest.banking.model.AccountType;
import com.hcl.rest.banking.repository.InMemoryAccountRepository;
import com.hcl.rest.common.BusinessRuleViolationException;
import com.hcl.rest.common.DuplicateResourceException;
import com.hcl.rest.common.InvalidInputException;
import com.hcl.rest.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * In-memory domain service for Smart Banking Accounts (Project Module 1).
 */
@Service
public class AccountService {

    private final InMemoryAccountRepository repository;
    private final AccountMapper mapper;

    public AccountService(InMemoryAccountRepository repository, AccountMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<AccountResponse> findAccounts(
            String customerId,
            String branchCode,
            AccountType accountType,
            AccountStatus status) {
        return repository.findAll().stream()
                .filter(acc -> customerId == null || customerId.isBlank()
                        || acc.getCustomerId().equalsIgnoreCase(customerId.trim()))
                .filter(acc -> branchCode == null || branchCode.isBlank()
                        || acc.getBranchCode().equalsIgnoreCase(branchCode.trim()))
                .filter(acc -> accountType == null || acc.getAccountType() == accountType)
                .filter(acc -> status == null || acc.getStatus() == status)
                .map(mapper::toResponse)
                .toList();
    }

    public AccountResponse getByAccountNumber(String accountNumber) {
        return mapper.toResponse(findOrThrow(accountNumber));
    }

    public AccountResponse create(CreateAccountRequest request) {
        if (request.customerId() == null || request.customerId().isBlank()
                || request.branchCode() == null || request.branchCode().isBlank()
                || request.accountType() == null || request.initialDeposit() == null) {
            throw new InvalidInputException("customerId, branchCode, accountType, and initialDeposit are required.");
        }
        if (request.initialDeposit().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleViolationException("initialDeposit cannot be negative.");
        }
        if (request.accountType() == AccountType.FD
                && request.initialDeposit().compareTo(new BigDecimal("10000.00")) < 0) {
            throw new BusinessRuleViolationException("Fixed Deposit (FD) requires at least 10000.00 initialDeposit.");
        }

        String accountNumber = repository.nextAccountNumber();
        if (repository.findByAccountNumber(accountNumber).isPresent()) {
            throw new DuplicateResourceException("Account already exists: " + accountNumber);
        }

        AccountEntity saved = repository.save(mapper.toEntity(accountNumber, request));
        return mapper.toResponse(saved);
    }

    public AccountResponse update(String accountNumber, UpdateAccountRequest request) {
        AccountEntity existing = findOrThrow(accountNumber);
        if (request.branchCode() == null || request.branchCode().isBlank()
                || request.accountType() == null || request.status() == null) {
            throw new InvalidInputException("branchCode, accountType, and status are required for PUT.");
        }
        existing.setBranchCode(request.branchCode().trim().toUpperCase());
        existing.setAccountType(request.accountType());
        existing.setStatus(request.status());
        existing.setUpdatedAt(Instant.now());
        return mapper.toResponse(repository.save(existing));
    }

    public AccountResponse patchStatus(String accountNumber, PatchAccountStatusRequest request) {
        AccountEntity existing = findOrThrow(accountNumber);
        if (request.status() == null) {
            throw new InvalidInputException("status is required for PATCH.");
        }
        if (request.status() == AccountStatus.CLOSED
                && existing.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new DuplicateResourceException(
                    "Cannot close account " + accountNumber + " with non-zero balance " + existing.getBalance());
        }
        existing.setStatus(request.status());
        existing.setUpdatedAt(Instant.now());
        return mapper.toResponse(repository.save(existing));
    }

    public void delete(String accountNumber) {
        AccountEntity existing = findOrThrow(accountNumber);
        if (existing.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new DuplicateResourceException(
                    "Cannot delete account " + accountNumber + " while balance is " + existing.getBalance());
        }
        repository.deleteByAccountNumber(accountNumber);
    }

    private AccountEntity findOrThrow(String accountNumber) {
        return repository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));
    }
}
