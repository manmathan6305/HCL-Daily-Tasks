package com.hcl.ai.loans.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "bank_customers")
public class LoanCustomerRef {

    @Id
    @Column(name = "customer_id", length = 15)
    private String customerId;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "email", nullable = false, unique = true, length = 120)
    private String email;

    @Column(name = "kyc_status", nullable = false, length = 20)
    private String kycStatus;

    protected LoanCustomerRef() {
    }

    public String getCustomerId() { return customerId; }
    public String getFullName() { return fullName; }
    public String getKycStatus() { return kycStatus; }
}
