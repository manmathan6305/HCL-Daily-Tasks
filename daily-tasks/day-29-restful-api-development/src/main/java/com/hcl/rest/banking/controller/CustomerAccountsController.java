package com.hcl.rest.banking.controller;

import com.hcl.rest.banking.dto.AccountResponse;
import com.hcl.rest.banking.model.AccountStatus;
import com.hcl.rest.banking.service.AccountService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Nested customer-accounts endpoint: /api/v1/customers/{customerId}/accounts.
 */
@RestController
@RequestMapping("/api/v1/customers")
public class CustomerAccountsController {

    private final AccountService accountService;

    public CustomerAccountsController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping(
            value = "/{customerId}/accounts",
            produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<List<AccountResponse>> getCustomerAccounts(
            @PathVariable String customerId,
            @RequestParam(required = false) AccountStatus status) {
        return ResponseEntity.ok(accountService.findByCustomerId(customerId, status));
    }
}
