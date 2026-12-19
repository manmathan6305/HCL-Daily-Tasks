package com.hcl.rest.banking.controller;

import com.hcl.rest.banking.dto.AccountResponse;
import com.hcl.rest.banking.dto.CreateAccountRequest;
import com.hcl.rest.banking.dto.CreateTransactionRequest;
import com.hcl.rest.banking.dto.PatchAccountRequest;
import com.hcl.rest.banking.dto.TransactionResponse;
import com.hcl.rest.banking.dto.UpdateAccountRequest;
import com.hcl.rest.banking.model.AccountStatus;
import com.hcl.rest.banking.model.AccountType;
import com.hcl.rest.banking.model.TxnChannel;
import com.hcl.rest.banking.model.TxnType;
import com.hcl.rest.banking.service.AccountService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Day 29 Project Task: Complete Smart Banking Accounts domain module
 * with JSON/XML content negotiation, partial PATCH, and nested /transactions endpoints.
 */
@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping(produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<List<AccountResponse>> listAccounts(
            @RequestParam(required = false) String customerId,
            @RequestParam(required = false) String branchCode,
            @RequestParam(required = false) AccountType accountType,
            @RequestParam(required = false) AccountStatus status) {
        return ResponseEntity.ok(accountService.findAccounts(customerId, branchCode, accountType, status));
    }

    @GetMapping(
            value = "/{accountNumber}",
            produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<AccountResponse> getAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(accountService.getByAccountNumber(accountNumber));
    }

    @PostMapping(
            consumes = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE },
            produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<AccountResponse> createAccount(@RequestBody CreateAccountRequest request) {
        AccountResponse created = accountService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{accountNumber}")
                .buildAndExpand(created.accountNumber())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping(
            value = "/{accountNumber}",
            consumes = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE },
            produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<AccountResponse> updateAccount(
            @PathVariable String accountNumber,
            @RequestBody UpdateAccountRequest request) {
        return ResponseEntity.ok(accountService.update(accountNumber, request));
    }

    @PatchMapping(
            value = "/{accountNumber}",
            consumes = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE },
            produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<AccountResponse> patchAccount(
            @PathVariable String accountNumber,
            @RequestBody PatchAccountRequest request) {
        return ResponseEntity.ok(accountService.patch(accountNumber, request));
    }

    @DeleteMapping("/{accountNumber}")
    public ResponseEntity<Void> deleteAccount(@PathVariable String accountNumber) {
        accountService.delete(accountNumber);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(
            value = "/{accountNumber}/transactions",
            produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<List<TransactionResponse>> listAccountTransactions(
            @PathVariable String accountNumber,
            @RequestParam(required = false) TxnType txnType,
            @RequestParam(required = false) TxnChannel channel) {
        return ResponseEntity.ok(accountService.listTransactions(accountNumber, txnType, channel));
    }

    @PostMapping(
            value = "/{accountNumber}/transactions",
            consumes = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE },
            produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<TransactionResponse> recordTransaction(
            @PathVariable String accountNumber,
            @RequestBody CreateTransactionRequest request) {
        TransactionResponse created = accountService.recordTransaction(accountNumber, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{transactionId}")
                .buildAndExpand(created.transactionId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
}
