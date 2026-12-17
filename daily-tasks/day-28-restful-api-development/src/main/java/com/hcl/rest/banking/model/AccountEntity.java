package com.hcl.rest.banking.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Internal Smart Banking Account domain entity.
 * Holds internalRiskScore and audit timestamps omitted from public AccountResponse DTOs.
 */
public class AccountEntity {

    private String accountNumber;
    private String customerId;
    private String branchCode;
    private AccountType accountType;
    private BigDecimal balance;
    private AccountStatus status;
    private LocalDate openedDate;
    private int internalRiskScore;
    private Instant updatedAt;

    public AccountEntity(
            String accountNumber,
            String customerId,
            String branchCode,
            AccountType accountType,
            BigDecimal balance,
            AccountStatus status,
            LocalDate openedDate,
            int internalRiskScore,
            Instant updatedAt) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.branchCode = branchCode;
        this.accountType = accountType;
        this.balance = balance;
        this.status = status;
        this.openedDate = openedDate;
        this.internalRiskScore = internalRiskScore;
        this.updatedAt = updatedAt;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getBranchCode() {
        return branchCode;
    }

    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public void setStatus(AccountStatus status) {
        this.status = status;
    }

    public LocalDate getOpenedDate() {
        return openedDate;
    }

    public void setOpenedDate(LocalDate openedDate) {
        this.openedDate = openedDate;
    }

    public int getInternalRiskScore() {
        return internalRiskScore;
    }

    public void setInternalRiskScore(int internalRiskScore) {
        this.internalRiskScore = internalRiskScore;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
