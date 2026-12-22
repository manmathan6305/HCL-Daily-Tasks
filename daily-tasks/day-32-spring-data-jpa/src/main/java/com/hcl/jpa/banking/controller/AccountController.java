package com.hcl.jpa.banking.controller;

import com.hcl.jpa.banking.dto.AccountResponse;
import com.hcl.jpa.banking.dto.CreateAccountRequest;
import com.hcl.jpa.banking.dto.CreateTransactionRequest;
import com.hcl.jpa.banking.dto.PatchAccountRequest;
import com.hcl.jpa.banking.dto.TransactionResponse;
import com.hcl.jpa.banking.dto.UpdateAccountRequest;
import com.hcl.jpa.banking.model.AccountStatus;
import com.hcl.jpa.banking.model.AccountType;
import com.hcl.jpa.banking.model.TxnChannel;
import com.hcl.jpa.banking.model.TxnType;
import com.hcl.jpa.banking.service.AccountService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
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

@Validated
@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private static final String ACCOUNT_PATTERN = "^ACC\\d{5,}$";
    private static final String ACCOUNT_MSG = "accountNumber must match ACC followed by at least 5 digits.";

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> listAccounts(
            @RequestParam(required = false) @Pattern(regexp = "^CUST\\d{3,6}$") String customerId,
            @RequestParam(required = false) @Pattern(regexp = "^BR\\d{3}$") String branchCode,
            @RequestParam(required = false) AccountType accountType,
            @RequestParam(required = false) AccountStatus status) {
        return ResponseEntity.ok(accountService.findAccounts(customerId, branchCode, accountType, status));
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> getAccount(
            @PathVariable @Pattern(regexp = ACCOUNT_PATTERN, message = ACCOUNT_MSG) String accountNumber) {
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

    @PutMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> updateAccount(
            @PathVariable @Pattern(regexp = ACCOUNT_PATTERN, message = ACCOUNT_MSG) String accountNumber,
            @Valid @RequestBody UpdateAccountRequest request) {
        return ResponseEntity.ok(accountService.update(accountNumber, request));
    }

    @PatchMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> patchAccount(
            @PathVariable @Pattern(regexp = ACCOUNT_PATTERN, message = ACCOUNT_MSG) String accountNumber,
            @Valid @RequestBody PatchAccountRequest request) {
        return ResponseEntity.ok(accountService.patch(accountNumber, request));
    }

    @DeleteMapping("/{accountNumber}")
    public ResponseEntity<Void> deleteAccount(
            @PathVariable @Pattern(regexp = ACCOUNT_PATTERN, message = ACCOUNT_MSG) String accountNumber) {
        accountService.delete(accountNumber);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{accountNumber}/transactions")
    public ResponseEntity<List<TransactionResponse>> listAccountTransactions(
            @PathVariable @Pattern(regexp = ACCOUNT_PATTERN, message = ACCOUNT_MSG) String accountNumber,
            @RequestParam(required = false) TxnType txnType,
            @RequestParam(required = false) TxnChannel channel) {
        return ResponseEntity.ok(accountService.listTransactions(accountNumber, txnType, channel));
    }

    @PostMapping("/{accountNumber}/transactions")
    public ResponseEntity<TransactionResponse> recordTransaction(
            @PathVariable @Pattern(regexp = ACCOUNT_PATTERN, message = ACCOUNT_MSG) String accountNumber,
            @Valid @RequestBody CreateTransactionRequest request) {
        TransactionResponse created = accountService.recordTransaction(accountNumber, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{transactionId}")
                .buildAndExpand(created.transactionId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
}
