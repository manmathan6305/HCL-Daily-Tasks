package com.hcl.banking.accounts.service;

import com.hcl.banking.accounts.dto.AccountResponse;
import com.hcl.banking.accounts.dto.CreateAccountRequest;
import com.hcl.banking.accounts.dto.CreateTransactionRequest;
import com.hcl.banking.accounts.dto.PatchAccountRequest;
import com.hcl.banking.accounts.dto.TransactionResponse;
import com.hcl.banking.accounts.dto.TransferRequest;
import com.hcl.banking.accounts.dto.TransferResponse;
import com.hcl.banking.accounts.dto.UpdateAccountRequest;
import com.hcl.banking.accounts.model.AccountEntity;
import com.hcl.banking.accounts.model.AccountStatus;
import com.hcl.banking.accounts.model.AccountType;
import com.hcl.banking.accounts.model.BranchEntity;
import com.hcl.banking.accounts.model.CustomerEntity;
import com.hcl.banking.accounts.model.TransactionEntity;
import com.hcl.banking.accounts.model.TxnChannel;
import com.hcl.banking.accounts.model.TxnType;
import com.hcl.banking.accounts.repository.AccountRepository;
import com.hcl.banking.accounts.repository.BranchRepository;
import com.hcl.banking.accounts.repository.CustomerRepository;
import com.hcl.banking.accounts.repository.TransactionRepository;
import com.hcl.banking.common.BusinessRuleViolationException;
import com.hcl.banking.common.InvalidInputException;
import com.hcl.banking.common.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final CustomerRepository customerRepository;
    private final BranchRepository branchRepository;

    public AccountService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            CustomerRepository customerRepository,
            BranchRepository branchRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.customerRepository = customerRepository;
        this.branchRepository = branchRepository;
    }

    @Transactional(readOnly = true)
    public Page<AccountResponse> listAccountsPaged(
            String customerId, String branchCode, AccountType accountType, AccountStatus status, Pageable pageable) {
        String normCust = (customerId == null || customerId.isBlank()) ? null : customerId.trim().toUpperCase();
        String normBranch = (branchCode == null || branchCode.isBlank()) ? null : branchCode.trim().toUpperCase();
        return accountRepository.searchAccountsPaged(normCust, normBranch, accountType, status, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public AccountResponse getByAccountNumber(String accountNumber) {
        return toResponse(findWithDetailsOrThrow(accountNumber));
    }

    @Transactional(readOnly = true)
    public BigDecimal getCustomerActiveTotalBalance(String customerId) {
        String normCust = customerId.trim().toUpperCase();
        if (!customerRepository.existsById(normCust)) {
            throw new ResourceNotFoundException("Customer not found: " + normCust);
        }
        return accountRepository.sumActiveBalanceByCustomerId(normCust);
    }

    @Transactional
    public AccountResponse create(CreateAccountRequest request) {
        String customerId = request.customerId().trim().toUpperCase();
        String branchCode = request.branchCode().trim().toUpperCase();
        CustomerEntity customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + customerId));
        BranchEntity branch = branchRepository.findById(branchCode)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found: " + branchCode));

        AccountEntity saved = accountRepository.saveAndFlush(new AccountEntity(
                nextAccountNumber(),
                customer,
                branch,
                request.accountType(),
                request.initialDeposit(),
                AccountStatus.ACTIVE,
                LocalDate.now(),
                request.ownerEmail().trim().toLowerCase(),
                Instant.now()
        ));
        return toResponse(saved);
    }

    @Transactional
    public AccountResponse update(String accountNumber, UpdateAccountRequest request) {
        AccountEntity existing = findWithDetailsOrThrow(accountNumber);
        BranchEntity branch = branchRepository.findById(request.branchCode().trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found: " + request.branchCode()));
        existing.setBranch(branch);
        existing.setAccountType(request.accountType());
        existing.setStatus(request.status());
        existing.setUpdatedAt(Instant.now());
        return toResponse(accountRepository.saveAndFlush(existing));
    }

    @Transactional
    public AccountResponse patch(String accountNumber, PatchAccountRequest request) {
        AccountEntity existing = findWithDetailsOrThrow(accountNumber);
        if ((request.branchCode() == null || request.branchCode().isBlank()) && request.status() == null) {
            throw new InvalidInputException("At least one field (branchCode or status) must be provided for PATCH.");
        }
        if (request.branchCode() != null && !request.branchCode().isBlank()) {
            BranchEntity branch = branchRepository.findById(request.branchCode().trim().toUpperCase())
                    .orElseThrow(() -> new ResourceNotFoundException("Branch not found: " + request.branchCode()));
            existing.setBranch(branch);
        }
        if (request.status() != null) {
            if (request.status() == AccountStatus.CLOSED && existing.getBalance().compareTo(BigDecimal.ZERO) > 0) {
                throw new BusinessRuleViolationException(
                        "Cannot close account " + accountNumber + " with non-zero balance " + existing.getBalance());
            }
            existing.setStatus(request.status());
        }
        existing.setUpdatedAt(Instant.now());
        return toResponse(accountRepository.saveAndFlush(existing));
    }

    @Transactional
    public void delete(String accountNumber) {
        AccountEntity existing = accountRepository.findById(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));
        if (existing.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessRuleViolationException(
                    "Cannot delete account " + accountNumber + " while balance is " + existing.getBalance());
        }
        accountRepository.delete(existing);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> listTransactionsPaged(
            String accountNumber, TxnType txnType, TxnChannel channel, Pageable pageable) {
        if (!accountRepository.existsById(accountNumber)) {
            throw new ResourceNotFoundException("Account not found: " + accountNumber);
        }
        return transactionRepository.searchTransactionsPaged(accountNumber, txnType, channel, pageable)
                .map(t -> new TransactionResponse(
                        t.getTransactionId(),
                        accountNumber,
                        t.getTxnType(),
                        t.getChannel(),
                        t.getAmount(),
                        t.getBalanceAfter(),
                        t.getTxnTimestamp(),
                        t.getDescription()
                ));
    }

    @Transactional
    public TransactionResponse recordTransaction(String accountNumber, CreateTransactionRequest request) {
        AccountEntity account = findWithDetailsOrThrow(accountNumber);
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new BusinessRuleViolationException(
                    "Account " + accountNumber + " is " + account.getStatus() + " and cannot accept transactions.");
        }
        BigDecimal nextBalance;
        if (request.txnType() == TxnType.DEBIT) {
            if (account.getBalance().compareTo(request.amount()) < 0) {
                throw new BusinessRuleViolationException("Insufficient funds in account " + accountNumber);
            }
            nextBalance = account.getBalance().subtract(request.amount());
        } else {
            nextBalance = account.getBalance().add(request.amount());
        }

        Instant now = Instant.now();
        account.setBalance(nextBalance);
        account.setUpdatedAt(now);
        accountRepository.saveAndFlush(account);

        TransactionEntity saved = transactionRepository.saveAndFlush(new TransactionEntity(
                "TXN" + nextTransactionSeq(),
                account,
                request.txnType(),
                request.channel(),
                request.amount(),
                nextBalance,
                now,
                "REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                request.description().trim()
        ));
        return new TransactionResponse(
                saved.getTransactionId(), account.getAccountNumber(), saved.getTxnType(), saved.getChannel(),
                saved.getAmount(), saved.getBalanceAfter(), saved.getTxnTimestamp(), saved.getDescription()
        );
    }

    @Transactional
    public TransferResponse transfer(TransferRequest request) {
        String srcNum = request.sourceAccountNumber().trim().toUpperCase();
        String destNum = request.destinationAccountNumber().trim().toUpperCase();
        AccountEntity source = findWithDetailsOrThrow(srcNum);
        AccountEntity destination = findWithDetailsOrThrow(destNum);

        if (source.getStatus() != AccountStatus.ACTIVE || destination.getStatus() != AccountStatus.ACTIVE) {
            throw new BusinessRuleViolationException("Both source and destination accounts must be ACTIVE.");
        }
        if (source.getBalance().compareTo(request.amount()) < 0) {
            throw new BusinessRuleViolationException("Insufficient funds in " + srcNum);
        }

        Instant now = Instant.now();
        String ref = "TRF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        int nextSeq = nextTransactionSeq();

        BigDecimal nextSourceBalance = source.getBalance().subtract(request.amount());
        source.setBalance(nextSourceBalance);
        source.setUpdatedAt(now);
        accountRepository.saveAndFlush(source);

        transactionRepository.saveAndFlush(new TransactionEntity(
                "TXN" + nextSeq, source, TxnType.DEBIT, TxnChannel.TRANSFER,
                request.amount(), nextSourceBalance, now, ref, ref + ": " + request.remarks().trim()));

        if (request.simulateCreditFailure()) {
            throw new BusinessRuleViolationException("Simulated destination failure; transfer rolled back.");
        }

        BigDecimal nextDestBalance = destination.getBalance().add(request.amount());
        destination.setBalance(nextDestBalance);
        destination.setUpdatedAt(now);
        accountRepository.saveAndFlush(destination);

        transactionRepository.saveAndFlush(new TransactionEntity(
                "TXN" + (nextSeq + 1), destination, TxnType.CREDIT, TxnChannel.TRANSFER,
                request.amount(), nextDestBalance, now, ref, ref + ": " + request.remarks().trim()));

        return new TransferResponse(
                ref, source.getAccountNumber(), destination.getAccountNumber(),
                request.amount(), nextSourceBalance, nextDestBalance, now, request.remarks().trim());
    }

    private AccountEntity findWithDetailsOrThrow(String accountNumber) {
        return accountRepository.findWithDetailsByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));
    }

    private AccountResponse toResponse(AccountEntity a) {
        return new AccountResponse(
                a.getAccountNumber(), a.getCustomer().getCustomerId(), a.getCustomer().getFullName(),
                a.getBranch().getBranchCode(), a.getBranch().getBranchName(),
                a.getAccountType(), a.getBalance(), a.getStatus(), a.getOpenedDate(),
                a.getOwnerEmail(), a.getVersion());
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

    private int nextTransactionSeq() {
        return transactionRepository.findAllTxnPrefixedIds().stream()
                .map(s -> s.substring(3))
                .filter(num -> num.chars().allMatch(Character::isDigit))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(5000) + 1;
    }
}
