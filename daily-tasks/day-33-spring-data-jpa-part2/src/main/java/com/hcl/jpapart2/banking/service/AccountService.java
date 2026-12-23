package com.hcl.jpapart2.banking.service;

import com.hcl.jpapart2.banking.dto.AccountResponse;
import com.hcl.jpapart2.banking.dto.CreateAccountRequest;
import com.hcl.jpapart2.banking.dto.TransactionResponse;
import com.hcl.jpapart2.banking.dto.TransferRequest;
import com.hcl.jpapart2.banking.dto.TransferResponse;
import com.hcl.jpapart2.banking.model.AccountEntity;
import com.hcl.jpapart2.banking.model.AccountStatus;
import com.hcl.jpapart2.banking.model.AccountType;
import com.hcl.jpapart2.banking.model.BranchEntity;
import com.hcl.jpapart2.banking.model.CustomerEntity;
import com.hcl.jpapart2.banking.model.TransactionEntity;
import com.hcl.jpapart2.banking.model.TxnChannel;
import com.hcl.jpapart2.banking.model.TxnType;
import com.hcl.jpapart2.banking.repository.AccountRepository;
import com.hcl.jpapart2.banking.repository.BranchRepository;
import com.hcl.jpapart2.banking.repository.CustomerRepository;
import com.hcl.jpapart2.banking.repository.TransactionRepository;
import com.hcl.jpapart2.common.BusinessRuleViolationException;
import com.hcl.jpapart2.common.InvalidInputException;
import com.hcl.jpapart2.common.ResourceNotFoundException;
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
        AccountEntity acc = accountRepository.findWithDetailsByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));
        return toResponse(acc);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> listTransactionsPaged(String accountNumber, Pageable pageable) {
        if (!accountRepository.existsById(accountNumber)) {
            throw new ResourceNotFoundException("Account not found: " + accountNumber);
        }
        return transactionRepository.findByAccount_AccountNumber(accountNumber, pageable)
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
    public AccountResponse create(CreateAccountRequest request) {
        CustomerEntity customer = customerRepository.findById(request.customerId().trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + request.customerId()));
        BranchEntity branch = branchRepository.findById(request.branchCode().trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found: " + request.branchCode()));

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

    /**
     * Concurrency-sensitive atomic fund transfer protected by @Transactional and @Version optimistic locking.
     * If simulateCreditFailure=true after debiting & flushing source, the entire transaction rolls back.
     */
    @Transactional
    public TransferResponse transfer(TransferRequest request) {
        String srcNum = request.sourceAccountNumber().trim().toUpperCase();
        String destNum = request.destinationAccountNumber().trim().toUpperCase();
        if (srcNum.equals(destNum)) {
            throw new InvalidInputException("Source and destination accounts must differ.");
        }

        AccountEntity source = accountRepository.findWithDetailsByAccountNumber(srcNum)
                .orElseThrow(() -> new ResourceNotFoundException("Source account not found: " + srcNum));
        AccountEntity destination = accountRepository.findWithDetailsByAccountNumber(destNum)
                .orElseThrow(() -> new ResourceNotFoundException("Destination account not found: " + destNum));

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
                "TXN" + nextSeq,
                source,
                TxnType.DEBIT,
                TxnChannel.TRANSFER,
                request.amount(),
                nextSourceBalance,
                now,
                ref,
                ref + ": " + request.remarks().trim()
        ));

        if (request.simulateCreditFailure()) {
            throw new BusinessRuleViolationException("Simulated destination credit failure; transfer rolled back.");
        }

        BigDecimal nextDestBalance = destination.getBalance().add(request.amount());
        destination.setBalance(nextDestBalance);
        destination.setUpdatedAt(now);
        accountRepository.saveAndFlush(destination);

        transactionRepository.saveAndFlush(new TransactionEntity(
                "TXN" + (nextSeq + 1),
                destination,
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

    private AccountResponse toResponse(AccountEntity a) {
        return new AccountResponse(
                a.getAccountNumber(),
                a.getCustomer().getCustomerId(),
                a.getCustomer().getFullName(),
                a.getBranch().getBranchCode(),
                a.getBranch().getBranchName(),
                a.getAccountType(),
                a.getBalance(),
                a.getStatus(),
                a.getOpenedDate(),
                a.getVersion()
        );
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
