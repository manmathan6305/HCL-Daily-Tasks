package com.hcl.banking.model;

/**
 * Domain model representing a Smart Banking branch.
 */
public record BranchInfo(
        String branchCode,
        String branchName,
        String city,
        String ifscCode,
        String region
) {
}
