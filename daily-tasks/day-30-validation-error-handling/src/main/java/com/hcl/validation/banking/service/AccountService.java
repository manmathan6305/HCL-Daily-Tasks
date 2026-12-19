package com.hcl.validation.banking.service;

import com.hcl.validation.banking.dto.AccountResponse;
import com.hcl.validation.banking.dto.CreateAccountRequest;
import com.hcl.validation.banking.dto.CreateTransactionRequest;
import com.hcl.validation.banking.dto.PatchAccountRequest;
import com.hcl.validation.banking.dto.TransactionResponse;
import com.hcl.validation.banking.dto.TransferRequest;
import com.hcl.validation.banking.dto.TransferResponse;
import com.hcl.validation.banking.dto.UpdateAccountRequest;
import com.hcl.validation.banking.mapper.AccountMapper;
import com.hcl.validation.banking.model.AccountEntity;
import com.hcl.validation.banking.model.AccountStatus;
import com.hcl.validation.banking.model.AccountType;
import com.hcl.validation.banking.model.TransactionEntity;
import com.hcl.validation.banking.model.TxnChannel;
import com.hcl.validation.banking.model.TxnType;
import com.hcl.validation.banking.repository.InMemoryAccountRepository;
import com.hcl.validation.banking.repository.InMemoryTransactionRepository;
import com.hcl.validation.common.BusinessRuleViolationException;
import com.hcl.validation.common.InvalidInputException;
import com.hcl.validation.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class AccountService {

    private final InMemoryAccountRepository accountRepository;
    private final InMemoryTransactionRepository transactionRepository;
    private final AccountMapper mapper;
    private final AtomicLong transferSeq = new AtomicLong(9000);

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
        List<AccountEntity> accounts = accountRepository.findByCustomerId(customerId.trim());
        if (accounts.isEmpty()) {
            throw new ResourceNotFoundException("No accounts found for customer: " + customerId);
        }
        return accounts.stream()
                .filter(acc -> status == null || acc.getStatus() == status)
                .map(mapper::toResponse)
                .toList();
    }

    public AccountResponse getByAccountNumber(String accountNumber) {
        return mapper.toResponse(findOrThrow(accountNumber));
    }

    public AccountResponse create(CreateAccountRequest request) {
        String accountNumber = accountRepository.nextAccountNumber();
        AccountEntity saved = accountRepository.save(mapper.toEntity(accountNumber, request));
        return mapper.toResponse(saved);
    }

    public AccountResponse update(String accountNumber, UpdateAccountRequest request) {
        AccountEntity existing = findOrThrow(accountNumber);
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
                throw new BusinessRuleViolationException(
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
            throw new BusinessRuleViolationException(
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
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new BusinessRuleViolationException(
                    "Account " + accountNumber + " is " + account.getStatus() + " and cannot accept transactions.");
        }

        BigDecimal nextBalance;
        if (request.txnType() == TxnType.DEBIT) {
            if (account.getBalance().compareTo(request.amount()) < 0) {
                throw new BusinessRuleViolationException(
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

    public synchronized TransferResponse transfer(TransferRequest request) {
        AccountEntity source = findOrThrow(request.sourceAccountNumber().trim().toUpperCase());
        AccountEntity destination = findOrThrow(request.destinationAccountNumber().trim().toUpperCase());

        if (source.getStatus() != AccountStatus.ACTIVE) {
            throw new BusinessRuleViolationException(
                    "Source account " + source.getAccountNumber() + " is " + source.getStatus() + ".");
        }
        if (destination.getStatus() != AccountStatus.ACTIVE) {
            throw new BusinessRuleViolationException(
                    "Destination account " + destination.getAccountNumber() + " is " + destination.getStatus() + ".");
        }
        if (source.getBalance().compareTo(request.amount()) < 0) {
            throw new BusinessRuleViolationException(
                    "Insufficient funds in " + source.getAccountNumber() + " for transfer of " + request.amount());
        }

        Instant now = Instant.now();
        BigDecimal nextSourceBalance = source.getBalance().subtract(request.amount());
        BigDecimal nextDestBalance = destination.getBalance().add(request.amount());

        source.setBalance(nextSourceBalance);
        source.setUpdatedAt(now);
        destination.setBalance(nextDestBalance);
        destination.setUpdatedAt(now);

        accountRepository.save(source);
        accountRepository.save(destination);

        String ref = "TRF" + transferSeq.incrementAndGet();
        transactionRepository.save(new TransactionEntity(
                transactionRepository.nextTransactionId(),
                source.getAccountNumber(),
                TxnType.DEBIT,
                TxnChannel.TRANSFER,
                request.amount(),
                nextSourceBalance,
                now,
                ref + ": " + request.remarks().trim()
        ));
        transactionRepository.save(new TransactionEntity(
                transactionRepository.nextTransactionId(),
                destination.getAccountNumber(),
                TxnType.CREDIT,
                TxnChannel.TRANSFER,
                request.amount(),
                nextDestBalance,
                now,
                ref + ": " + request.remarks().trim()
        ));

        return new TransferResponse(
                ref,
                source.getAccountNumber(),
                destination.getAccountNumber(),
                request.amount(),
                nextSourceBalance,
                nextDestBalance,
                now,
                request.remarks().trim()
        );
    }

    private AccountEntity findOrThrow(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));
    }
}
