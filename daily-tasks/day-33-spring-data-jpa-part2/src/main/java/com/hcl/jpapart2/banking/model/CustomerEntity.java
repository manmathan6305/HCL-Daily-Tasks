package com.hcl.jpapart2.banking.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bank_customers")
public class CustomerEntity {

    @Id
    @Column(name = "customer_id", length = 15)
    private String customerId;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "email", nullable = false, unique = true, length = 120)
    private String email;

    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    @Column(name = "kyc_status", nullable = false, length = 20)
    private String kycStatus;

    @Column(name = "city", nullable = false, length = 50)
    private String city;

    @Column(name = "referred_by", length = 15)
    private String referredBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
    private List<AccountEntity> accounts = new ArrayList<>();

    protected CustomerEntity() {
    }

    public String getCustomerId() { return customerId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getKycStatus() { return kycStatus; }
    public String getCity() { return city; }
    public String getReferredBy() { return referredBy; }
    public Instant getCreatedAt() { return createdAt; }
    public List<AccountEntity> getAccounts() { return accounts; }
}
