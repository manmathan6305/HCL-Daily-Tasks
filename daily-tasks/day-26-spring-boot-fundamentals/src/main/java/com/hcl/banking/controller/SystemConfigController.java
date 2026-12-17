package com.hcl.banking.controller;

import com.hcl.banking.dto.SystemConfigResponse;
import com.hcl.banking.model.BranchInfo;
import com.hcl.banking.service.BankingSystemService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Skeleton REST controller for verifying active profile configuration and seeded branches.
 */
@RestController
@RequestMapping("/api/v1/system")
public class SystemConfigController {

    private final BankingSystemService bankingSystemService;

    public SystemConfigController(BankingSystemService bankingSystemService) {
        this.bankingSystemService = bankingSystemService;
    }

    @GetMapping("/config")
    public ResponseEntity<SystemConfigResponse> getConfig() {
        return ResponseEntity.ok(bankingSystemService.getSystemConfig());
    }

    @GetMapping("/branches")
    public ResponseEntity<List<BranchInfo>> getBranches() {
        return ResponseEntity.ok(bankingSystemService.listBranches());
    }
}
