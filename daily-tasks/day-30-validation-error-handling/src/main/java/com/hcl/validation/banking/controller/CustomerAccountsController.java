package com.hcl.validation.banking.controller;

import com.hcl.validation.banking.dto.AccountResponse;
import com.hcl.validation.banking.model.AccountStatus;
import com.hcl.validation.banking.service.AccountService;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
            @PathVariable @Pattern(regexp = "^CUST\\d{3,6}$", message = "customerId must match CUST followed by 3 to 6 digits.") String customerId,
            @RequestParam(required = false) AccountStatus status) {
        return ResponseEntity.ok(accountService.findByCustomerId(customerId, status));
    }
}
