package com.hcl.security.banking;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "bank_accounts")
public class AccountEntity {

    @Id
    @Column(name = "account_number", length = 20)
    private String accountNumber;

    @Column(name = "customer_id", nullable = false, length = 15)
    private String customerId;

    @Column(name = "branch_code", nullable = false, length = 10)
    private String branchCode;

    @Column(name = "account_type", nullable = false, length = 20)
    private String accountType;

    @Column(name = "balance", nullable = false, precision = 15, scale = 2)
    private BigDecimal balance;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    protected AccountEntity() {}

    public AccountEntity(String accountNumber, String customerId, String branchCode, String accountType, BigDecimal balance, String status) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.branchCode = branchCode;
        this.accountType = accountType;
        this.balance = balance;
        this.status = status;
    }

    public String getAccountNumber() { return accountNumber; }
    public String getCustomerId() { return customerId; }
    public String getBranchCode() { return branchCode; }
    public String getAccountType() { return accountType; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public String getStatus() { return status; }
}
