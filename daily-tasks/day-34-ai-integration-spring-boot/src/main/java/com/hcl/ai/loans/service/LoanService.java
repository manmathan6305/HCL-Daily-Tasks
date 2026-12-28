package com.hcl.ai.loans.service;

import com.hcl.ai.common.BusinessRuleViolationException;
import com.hcl.ai.common.ResourceNotFoundException;
import com.hcl.ai.loans.dto.CreateLoanRequest;
import com.hcl.ai.loans.dto.LoanResponse;
import com.hcl.ai.loans.dto.UpdateLoanStatusRequest;
import com.hcl.ai.loans.model.LoanCustomerRef;
import com.hcl.ai.loans.model.LoanDisbursementAccount;
import com.hcl.ai.loans.model.LoanEntity;
import com.hcl.ai.loans.model.LoanStatus;
import com.hcl.ai.loans.repository.LoanAccountRepository;
import com.hcl.ai.loans.repository.LoanCustomerRepository;
import com.hcl.ai.loans.repository.LoanRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final LoanCustomerRepository customerRepository;
    private final LoanAccountRepository accountRepository;

    public LoanService(
            LoanRepository loanRepository,
            LoanCustomerRepository customerRepository,
            LoanAccountRepository accountRepository) {
        this.loanRepository = loanRepository;
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
    }

    @Transactional(readOnly = true)
    public Page<LoanResponse> listLoansPaged(String customerId, LoanStatus status, Pageable pageable) {
        String normCust = (customerId == null || customerId.isBlank()) ? null : customerId.trim().toUpperCase();
        return loanRepository.searchLoansPaged(normCust, status, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public LoanResponse getByLoanId(String loanId) {
        LoanEntity loan = loanRepository.findWithDetailsByLoanId(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found: " + loanId));
        return toResponse(loan);
    }

    @Transactional
    public LoanResponse apply(CreateLoanRequest request) {
        String custId = request.customerId().trim().toUpperCase();
        String accNum = request.disbursementAccountNumber().trim().toUpperCase();

        LoanCustomerRef customer = customerRepository.findById(custId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + custId));
        if (!"VERIFIED".equalsIgnoreCase(customer.getKycStatus())) {
            throw new BusinessRuleViolationException("Customer KYC must be VERIFIED to apply for a loan.");
        }

        LoanDisbursementAccount account = accountRepository.findById(accNum)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accNum));
        if (!account.getCustomerId().equalsIgnoreCase(custId)) {
            throw new BusinessRuleViolationException("Disbursement account must belong to applicant " + custId);
        }
        if (!"ACTIVE".equalsIgnoreCase(account.getStatus())) {
            throw new BusinessRuleViolationException("Disbursement account must be ACTIVE.");
        }

        LoanEntity saved = loanRepository.saveAndFlush(new LoanEntity(
                nextLoanId(),
                customer,
                account,
                request.loanType(),
                request.principalAmount(),
                request.interestRate(),
                request.tenureMonths(),
                LoanStatus.PENDING,
                Instant.now()
        ));
        return toResponse(saved);
    }

    /**
     * Atomically transitions loan status and credits disbursement account when DISBURSED.
     */
    @Transactional
    public LoanResponse updateStatus(String loanId, UpdateLoanStatusRequest request) {
        LoanEntity loan = loanRepository.findWithDetailsByLoanId(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found: " + loanId));

        LoanStatus target = request.status();
        if (loan.getStatus() == LoanStatus.DISBURSED || loan.getStatus() == LoanStatus.REJECTED) {
            throw new BusinessRuleViolationException("Terminal loan status " + loan.getStatus() + " cannot transition.");
        }
        if (target == LoanStatus.DISBURSED) {
            if (loan.getStatus() != LoanStatus.APPROVED) {
                throw new BusinessRuleViolationException("Loan must be APPROVED before DISBURSED.");
            }
            LoanDisbursementAccount account = loan.getDisbursementAccount();
            if (!"ACTIVE".equalsIgnoreCase(account.getStatus())) {
                throw new BusinessRuleViolationException("Cannot disburse into inactive account " + account.getAccountNumber());
            }
            BigDecimal nextBalance = account.getBalance().add(loan.getPrincipalAmount());
            account.setBalance(nextBalance);
            accountRepository.saveAndFlush(account);
        }

        loan.setStatus(target);
        return toResponse(loanRepository.saveAndFlush(loan));
    }

    private LoanResponse toResponse(LoanEntity l) {
        return new LoanResponse(
                l.getLoanId(),
                l.getCustomer().getCustomerId(),
                l.getCustomer().getFullName(),
                l.getDisbursementAccount().getAccountNumber(),
                l.getDisbursementAccount().getBalance(),
                l.getLoanType(),
                l.getPrincipalAmount(),
                l.getInterestRate(),
                l.getTenureMonths(),
                l.getStatus(),
                l.getCreatedAt()
        );
    }

    private String nextLoanId() {
        int max = loanRepository.findAllLnIds().stream()
                .map(s -> s.substring(2))
                .filter(num -> num.chars().allMatch(Character::isDigit))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(2000);
        return "LN" + (max + 1);
    }
}
