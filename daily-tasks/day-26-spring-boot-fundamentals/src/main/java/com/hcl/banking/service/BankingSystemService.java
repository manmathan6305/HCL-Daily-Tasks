package com.hcl.banking.service;

import com.hcl.banking.config.BankingServiceProperties;
import com.hcl.banking.dto.SystemConfigResponse;
import com.hcl.banking.model.BranchInfo;
import com.hcl.banking.repository.InMemoryBranchRepository;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * Domain service layer exposing profile configuration and seeded branch summaries.
 */
@Service
public class BankingSystemService {

    private final BankingServiceProperties properties;
    private final InMemoryBranchRepository branchRepository;
    private final Environment environment;

    public BankingSystemService(
            BankingServiceProperties properties,
            InMemoryBranchRepository branchRepository,
            Environment environment) {
        this.properties = properties;
        this.branchRepository = branchRepository;
        this.environment = environment;
    }

    public SystemConfigResponse getSystemConfig() {
        List<String> activeProfiles = Arrays.asList(environment.getActiveProfiles());
        return new SystemConfigResponse(
                environment.getProperty("spring.application.name", "banking-service"),
                activeProfiles,
                properties.environmentName(),
                properties.dailyTransferLimit(),
                properties.otpExpirySeconds(),
                properties.supportEmail(),
                properties.auditLogEnabled(),
                branchRepository.count()
        );
    }

    public List<BranchInfo> listBranches() {
        return branchRepository.findAll();
    }
}
