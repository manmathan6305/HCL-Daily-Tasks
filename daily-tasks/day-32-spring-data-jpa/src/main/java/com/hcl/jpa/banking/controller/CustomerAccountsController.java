package com.hcl.jpa.banking.controller;

import com.hcl.jpa.banking.dto.AccountResponse;
import com.hcl.jpa.banking.model.AccountStatus;
import com.hcl.jpa.banking.service.AccountService;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Validated
@RestController
@RequestMapping("/api/v1/customers/{customerId}/accounts")
public class CustomerAccountsController {

    private final AccountService accountService;

    public CustomerAccountsController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> listCustomerAccounts(
            @PathVariable @Pattern(regexp = "^CUST\\d{3,6}$") String customerId,
            @RequestParam(required = false) AccountStatus status) {
        return ResponseEntity.ok(accountService.findByCustomerId(customerId, status));
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getCustomerBalanceSummary(
            @PathVariable @Pattern(regexp = "^CUST\\d{3,6}$") String customerId) {
        BigDecimal totalActive = accountService.getCustomerActiveTotalBalance(customerId);
        return ResponseEntity.ok(Map.of(
                "customerId", customerId.toUpperCase(),
                "totalActiveBalance", totalActive
        ));
    }
}
