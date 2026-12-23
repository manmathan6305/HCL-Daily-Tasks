package com.hcl.jpapart2.banking.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "branches")
public class BranchEntity {

    @Id
    @Column(name = "branch_code", length = 10)
    private String branchCode;

    @Column(name = "branch_name", nullable = false, length = 80)
    private String branchName;

    @Column(name = "city", nullable = false, length = 50)
    private String city;

    @Column(name = "ifsc_code", nullable = false, unique = true, length = 15)
    private String ifscCode;

    @Column(name = "region", nullable = false, length = 20)
    private String region;

    @OneToMany(mappedBy = "branch", fetch = FetchType.LAZY)
    private List<AccountEntity> accounts = new ArrayList<>();

    protected BranchEntity() {
    }

    public String getBranchCode() { return branchCode; }
    public String getBranchName() { return branchName; }
    public String getCity() { return city; }
    public String getIfscCode() { return ifscCode; }
    public String getRegion() { return region; }
    public List<AccountEntity> getAccounts() { return accounts; }
}
