package com.hcl.jpa.banking.service;

import com.hcl.jpa.banking.dto.AccountResponse;
import com.hcl.jpa.banking.dto.CreateAccountRequest;
import com.hcl.jpa.banking.dto.CreateTransactionRequest;
import com.hcl.jpa.banking.dto.PatchAccountRequest;
import com.hcl.jpa.banking.dto.TransactionResponse;
import com.hcl.jpa.banking.dto.TransferRequest;
import com.hcl.jpa.banking.dto.TransferResponse;
import com.hcl.jpa.banking.dto.UpdateAccountRequest;
import com.hcl.jpa.banking.mapper.AccountMapper;
import com.hcl.jpa.banking.model.AccountEntity;
import com.hcl.jpa.banking.model.AccountStatus;
import com.hcl.jpa.banking.model.AccountType;
import com.hcl.jpa.banking.model.TransactionEntity;
import com.hcl.jpa.banking.model.TxnChannel;
import com.hcl.jpa.banking.model.TxnType;
import com.hcl.jpa.banking.repository.AccountRepository;
import com.hcl.jpa.banking.repository.BranchRepository;
import com.hcl.jpa.banking.repository.CustomerRepository;
import com.hcl.jpa.banking.repository.TransactionRepository;
import com.hcl.jpa.common.BusinessRuleViolationException;
import com.hcl.jpa.common.InvalidInputException;
import com.hcl.jpa.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final CustomerRepository customerRepository;
    private final BranchRepository branchRepository;
    private final AccountMapper mapper;

    public AccountService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            CustomerRepository customerRepository,
            BranchRepository branchRepository,
            AccountMapper mapper) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.customerRepository = customerRepository;
        this.branchRepository = branchRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> findAccounts(
            String customerId, String branchCode, AccountType accountType, AccountStatus status) {
        String normCust = (customerId == null || customerId.isBlank()) ? null : customerId.trim().toUpperCase();
        String normBranch = (branchCode == null || branchCode.isBlank()) ? null : branchCode.trim().toUpperCase();
        return accountRepository.searchAccounts(normCust, normBranch, accountType, status).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> findByCustomerId(String customerId, AccountStatus status) {
        String normalized = customerId.trim().toUpperCase();
        List<AccountEntity> accounts = status == null
                ? accountRepository.findByCustomerIdIgnoreCaseOrderByAccountNumberAsc(normalized)
                : accountRepository.findByCustomerIdIgnoreCaseAndStatusOrderByAccountNumberAsc(normalized, status);
        if (accounts.isEmpty() && !customerRepository.existsById(normalized)) {
            throw new ResourceNotFoundException("No accounts found for customer: " + customerId);
        }
        if (accounts.isEmpty()) {
            throw new ResourceNotFoundException("No matching accounts found for customer: " + customerId);
        }
        return accounts.stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BigDecimal getCustomerActiveTotalBalance(String customerId) {
        String normalized = customerId.trim().toUpperCase();
        if (!customerRepository.existsById(normalized)) {
            throw new ResourceNotFoundException("Customer not found: " + customerId);
        }
        return accountRepository.sumActiveBalanceByCustomerId(normalized);
    }

    @Transactional(readOnly = true)
    public AccountResponse getByAccountNumber(String accountNumber) {
        return mapper.toResponse(findOrThrow(accountNumber));
    }

    @Transactional
    public AccountResponse create(CreateAccountRequest request) {
        String customerId = request.customerId().trim().toUpperCase();
        String branchCode = request.branchCode().trim().toUpperCase();
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found: " + customerId);
        }
        if (!branchRepository.existsById(branchCode)) {
            throw new ResourceNotFoundException("Branch not found: " + branchCode);
        }
        String accountNumber = nextAccountNumber();
        AccountEntity saved = accountRepository.save(mapper.toEntity(accountNumber, request));
        return mapper.toResponse(saved);
    }

    @Transactional
    public AccountResponse update(String accountNumber, UpdateAccountRequest request) {
        AccountEntity existing = findOrThrow(accountNumber);
        String branchCode = request.branchCode().trim().toUpperCase();
        if (!branchRepository.existsById(branchCode)) {
            throw new ResourceNotFoundException("Branch not found: " + branchCode);
        }
        existing.setBranchCode(branchCode);
        existing.setAccountType(request.accountType());
        existing.setStatus(request.status());
        existing.setUpdatedAt(Instant.now());
        return mapper.toResponse(accountRepository.save(existing));
    }

    @Transactional
    public AccountResponse patch(String accountNumber, PatchAccountRequest request) {
        AccountEntity existing = findOrThrow(accountNumber);
        if ((request.branchCode() == null || request.branchCode().isBlank()) && request.status() == null) {
            throw new InvalidInputException("At least one field (branchCode or status) must be provided for PATCH.");
        }
        if (request.branchCode() != null && !request.branchCode().isBlank()) {
            String branchCode = request.branchCode().trim().toUpperCase();
            if (!branchRepository.existsById(branchCode)) {
                throw new ResourceNotFoundException("Branch not found: " + branchCode);
            }
            existing.setBranchCode(branchCode);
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

    @Transactional
    public void delete(String accountNumber) {
        AccountEntity existing = findOrThrow(accountNumber);
        if (existing.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessRuleViolationException(
                    "Cannot delete account " + accountNumber + " while balance is " + existing.getBalance());
        }
        accountRepository.delete(existing);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> listTransactions(
            String accountNumber, TxnType txnType, TxnChannel channel) {
        findOrThrow(accountNumber);
        return transactionRepository.searchTransactions(accountNumber, txnType, channel).stream()
                .map(mapper::toTransactionResponse)
                .toList();
    }

    @Transactional
    public TransactionResponse recordTransaction(String accountNumber, CreateTransactionRequest request) {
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
        Instant now = Instant.now();
        account.setBalance(nextBalance);
        account.setUpdatedAt(now);
        accountRepository.save(account);

        TransactionEntity savedTxn = transactionRepository.save(new TransactionEntity(
                nextTransactionId(),
                account.getAccountNumber(),
                request.txnType(),
                request.channel(),
                request.amount(),
                nextBalance,
                now,
                "REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                request.description().trim()
        ));
        return mapper.toTransactionResponse(savedTxn);
    }

    @Transactional
    public TransferResponse transfer(TransferRequest request) {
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

        String ref = "TRF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String baseTxnId = nextTransactionId();
        int nextSeq = Integer.parseInt(baseTxnId.substring(3));

        transactionRepository.save(new TransactionEntity(
                "TXN" + nextSeq,
                source.getAccountNumber(),
                TxnType.DEBIT,
                TxnChannel.TRANSFER,
                request.amount(),
                nextSourceBalance,
                now,
                ref,
                ref + ": " + request.remarks().trim()
        ));
        transactionRepository.save(new TransactionEntity(
                "TXN" + (nextSeq + 1),
                destination.getAccountNumber(),
                TxnType.CREDIT,
                TxnChannel.TRANSFER,
                request.amount(),
                nextDestBalance,
                now,
                ref,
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
        return accountRepository.findById(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));
    }

    private String nextAccountNumber() {
        int max = accountRepository.findAllAccPrefixedNumbers().stream()
                .map(s -> s.substring(3))
                .filter(num -> num.chars().allMatch(Character::isDigit))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(10000);
        return "ACC" + (max + 1);
    }

    private String nextTransactionId() {
        int max = transactionRepository.findAllTxnPrefixedIds().stream()
                .map(s -> s.substring(3))
                .filter(num -> num.chars().allMatch(Character::isDigit))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(5000);
        return "TXN" + (max + 1);
    }
}
