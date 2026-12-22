package com.hcl.jpa.banking.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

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

    protected BranchEntity() {
    }

    public String getBranchCode() { return branchCode; }
    public String getBranchName() { return branchName; }
    public String getCity() { return city; }
    public String getIfscCode() { return ifscCode; }
    public String getRegion() { return region; }
}
