package com.hcl.rest.banking.service;

import com.hcl.rest.banking.dto.AccountResponse;
import com.hcl.rest.banking.dto.CreateAccountRequest;
import com.hcl.rest.banking.dto.CreateTransactionRequest;
import com.hcl.rest.banking.dto.PatchAccountRequest;
import com.hcl.rest.banking.dto.TransactionResponse;
import com.hcl.rest.banking.dto.UpdateAccountRequest;
import com.hcl.rest.banking.mapper.AccountMapper;
import com.hcl.rest.banking.model.AccountEntity;
import com.hcl.rest.banking.model.AccountStatus;
import com.hcl.rest.banking.model.AccountType;
import com.hcl.rest.banking.model.TransactionEntity;
import com.hcl.rest.banking.model.TxnChannel;
import com.hcl.rest.banking.model.TxnType;
import com.hcl.rest.banking.repository.InMemoryAccountRepository;
import com.hcl.rest.banking.repository.InMemoryTransactionRepository;
import com.hcl.rest.common.BusinessRuleViolationException;
import com.hcl.rest.common.DuplicateResourceException;
import com.hcl.rest.common.InvalidInputException;
import com.hcl.rest.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class AccountService {

    private final InMemoryAccountRepository accountRepository;
    private final InMemoryTransactionRepository transactionRepository;
    private final AccountMapper mapper;

    public AccountService(
            InMemoryAccountRepository accountRepository,
            InMemoryTransactionRepository transactionRepository,
            AccountMapper mapper) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.mapper = mapper;
    }

    public List<AccountResponse> findAccounts(
            String customerId,
            String branchCode,
            AccountType accountType,
            AccountStatus status) {
        return accountRepository.findAll().stream()
                .filter(acc -> customerId == null || customerId.isBlank()
                        || acc.getCustomerId().equalsIgnoreCase(customerId.trim()))
                .filter(acc -> branchCode == null || branchCode.isBlank()
                        || acc.getBranchCode().equalsIgnoreCase(branchCode.trim()))
                .filter(acc -> accountType == null || acc.getAccountType() == accountType)
                .filter(acc -> status == null || acc.getStatus() == status)
                .map(mapper::toResponse)
                .toList();
    }

    public List<AccountResponse> findByCustomerId(String customerId, AccountStatus status) {
        List<AccountEntity> customerAccounts = accountRepository.findByCustomerId(customerId.trim());
        if (customerAccounts.isEmpty()) {
            throw new ResourceNotFoundException("No accounts found for customer: " + customerId);
        }
        return customerAccounts.stream()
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

        String accountNumber = accountRepository.nextAccountNumber();
        AccountEntity saved = accountRepository.save(mapper.toEntity(accountNumber, request));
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
        return mapper.toResponse(accountRepository.save(existing));
    }

    public AccountResponse patch(String accountNumber, PatchAccountRequest request) {
        AccountEntity existing = findOrThrow(accountNumber);
        if ((request.branchCode() == null || request.branchCode().isBlank()) && request.status() == null) {
            throw new InvalidInputException("At least one field (branchCode or status) must be provided for PATCH.");
        }
        if (request.branchCode() != null && !request.branchCode().isBlank()) {
            existing.setBranchCode(request.branchCode().trim().toUpperCase());
        }
        if (request.status() != null) {
            if (request.status() == AccountStatus.CLOSED
                    && existing.getBalance().compareTo(BigDecimal.ZERO) > 0) {
                throw new DuplicateResourceException(
                        "Cannot close account " + accountNumber + " with non-zero balance " + existing.getBalance());
            }
            existing.setStatus(request.status());
        }
        existing.setUpdatedAt(Instant.now());
        return mapper.toResponse(accountRepository.save(existing));
    }

    public void delete(String accountNumber) {
        AccountEntity existing = findOrThrow(accountNumber);
        if (existing.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new DuplicateResourceException(
                    "Cannot delete account " + accountNumber + " while balance is " + existing.getBalance());
        }
        accountRepository.deleteByAccountNumber(accountNumber);
    }

    public List<TransactionResponse> listTransactions(
            String accountNumber, TxnType txnType, TxnChannel channel) {
        findOrThrow(accountNumber);
        return transactionRepository.findByAccountNumber(accountNumber).stream()
                .filter(txn -> txnType == null || txn.getTxnType() == txnType)
                .filter(txn -> channel == null || txn.getChannel() == channel)
                .map(mapper::toTransactionResponse)
                .toList();
    }

    public synchronized TransactionResponse recordTransaction(
            String accountNumber, CreateTransactionRequest request) {
        AccountEntity account = findOrThrow(accountNumber);
        if (request.txnType() == null || request.channel() == null
                || request.amount() == null || request.description() == null || request.description().isBlank()) {
            throw new InvalidInputException("txnType, channel, amount, and description are required.");
        }
        if (request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleViolationException("Transaction amount must be > 0.");
        }
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new DuplicateResourceException(
                    "Account " + accountNumber + " is " + account.getStatus() + " and cannot accept transactions.");
        }

        BigDecimal nextBalance;
        if (request.txnType() == TxnType.DEBIT) {
            if (account.getBalance().compareTo(request.amount()) < 0) {
                throw new DuplicateResourceException(
                        "Insufficient funds in account " + accountNumber + " for debit of " + request.amount());
            }
            nextBalance = account.getBalance().subtract(request.amount());
        } else {
            nextBalance = account.getBalance().add(request.amount());
        }

        account.setBalance(nextBalance);
        account.setUpdatedAt(Instant.now());
        accountRepository.save(account);

        TransactionEntity savedTxn = transactionRepository.save(new TransactionEntity(
                transactionRepository.nextTransactionId(),
                accountNumber,
                request.txnType(),
                request.channel(),
                request.amount(),
                nextBalance,
                Instant.now(),
                request.description().trim()
        ));
        return mapper.toTransactionResponse(savedTxn);
    }

    private AccountEntity findOrThrow(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));
    }
}
