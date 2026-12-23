package com.hcl.jpapart2.banking.controller;

import com.hcl.jpapart2.banking.dto.AccountResponse;
import com.hcl.jpapart2.banking.dto.CreateAccountRequest;
import com.hcl.jpapart2.banking.dto.TransactionResponse;
import com.hcl.jpapart2.banking.model.AccountStatus;
import com.hcl.jpapart2.banking.model.AccountType;
import com.hcl.jpapart2.banking.service.AccountService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@Validated
@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public ResponseEntity<Page<AccountResponse>> listAccountsPaged(
            @RequestParam(required = false) @Pattern(regexp = "^CUST\\d{3,6}$") String customerId,
            @RequestParam(required = false) @Pattern(regexp = "^BR\\d{3}$") String branchCode,
            @RequestParam(required = false) AccountType accountType,
            @RequestParam(required = false) AccountStatus status,
            @PageableDefault(size = 5, sort = "balance", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(accountService.listAccountsPaged(customerId, branchCode, accountType, status, pageable));
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> getAccount(
            @PathVariable @Pattern(regexp = "^ACC\\d{5,}$") String accountNumber) {
        return ResponseEntity.ok(accountService.getByAccountNumber(accountNumber));
    }

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        AccountResponse created = accountService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{accountNumber}")
                .buildAndExpand(created.accountNumber())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{accountNumber}/transactions")
    public ResponseEntity<Page<TransactionResponse>> listAccountTransactionsPaged(
            @PathVariable @Pattern(regexp = "^ACC\\d{5,}$") String accountNumber,
            @PageableDefault(size = 5, sort = "txnTimestamp", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(accountService.listTransactionsPaged(accountNumber, pageable));
    }
}
