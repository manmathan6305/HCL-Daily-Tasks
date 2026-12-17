package com.hcl.banking.repository;

import com.hcl.banking.model.BranchInfo;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * In-memory skeleton repository for Smart Banking branches.
 */
@Repository
public class InMemoryBranchRepository {

    private final List<BranchInfo> branches = List.of(
            new BranchInfo("BR001", "Chennai Main Branch", "Chennai", "HCLB0000001", "SOUTH"),
            new BranchInfo("BR002", "Bengaluru Tech Park", "Bengaluru", "HCLB0000002", "SOUTH"),
            new BranchInfo("BR003", "Mumbai Fort", "Mumbai", "HCLB0000003", "WEST")
    );

    public List<BranchInfo> findAll() {
        return branches;
    }

    public int count() {
        return branches.size();
    }
}
