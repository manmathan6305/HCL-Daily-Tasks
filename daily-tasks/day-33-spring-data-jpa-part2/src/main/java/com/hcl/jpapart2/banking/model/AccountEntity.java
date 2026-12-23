package com.hcl.jpapart2.banking.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bank_accounts")
public class AccountEntity {

    @Id
    @Column(name = "account_number", length = 20)
    private String accountNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerEntity customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_code", nullable = false)
    private BranchEntity branch;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 20)
    private AccountType accountType;

    @Column(name = "balance", nullable = false, precision = 15, scale = 2)
    private BigDecimal balance;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AccountStatus status;

    @Column(name = "opened_date", nullable = false)
    private LocalDate openedDate;

    @Column(name = "owner_email", nullable = false, length = 120)
    private String ownerEmail;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "account", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<TransactionEntity> transactions = new ArrayList<>();

    protected AccountEntity() {
    }

    public AccountEntity(
            String accountNumber,
            CustomerEntity customer,
            BranchEntity branch,
            AccountType accountType,
            BigDecimal balance,
            AccountStatus status,
            LocalDate openedDate,
            String ownerEmail,
            Instant updatedAt) {
        this.accountNumber = accountNumber;
        this.customer = customer;
        this.branch = branch;
        this.accountType = accountType;
        this.balance = balance;
        this.status = status;
        this.openedDate = openedDate;
        this.ownerEmail = ownerEmail;
        this.updatedAt = updatedAt;
    }

    public String getAccountNumber() { return accountNumber; }
    public CustomerEntity getCustomer() { return customer; }
    public BranchEntity getBranch() { return branch; }
    public void setBranch(BranchEntity branch) { this.branch = branch; }
    public AccountType getAccountType() { return accountType; }
    public void setAccountType(AccountType accountType) { this.accountType = accountType; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public AccountStatus getStatus() { return status; }
    public void setStatus(AccountStatus status) { this.status = status; }
    public LocalDate getOpenedDate() { return openedDate; }
    public String getOwnerEmail() { return ownerEmail; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    public List<TransactionEntity> getTransactions() { return transactions; }
}
