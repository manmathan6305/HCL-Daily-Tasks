package com.hcl.validation.banking.controller;

import com.hcl.validation.banking.dto.AccountResponse;
import com.hcl.validation.banking.dto.CreateAccountRequest;
import com.hcl.validation.banking.dto.CreateTransactionRequest;
import com.hcl.validation.banking.dto.PatchAccountRequest;
import com.hcl.validation.banking.dto.TransactionResponse;
import com.hcl.validation.banking.dto.UpdateAccountRequest;
import com.hcl.validation.banking.model.AccountStatus;
import com.hcl.validation.banking.model.AccountType;
import com.hcl.validation.banking.model.TxnChannel;
import com.hcl.validation.banking.model.TxnType;
import com.hcl.validation.banking.service.AccountService;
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
            @RequestParam(required = false) @Pattern(regexp = "^CUST\\d{3,6}$", message = "customerId must match CUST followed by 3 to 6 digits.") String customerId,
            @RequestParam(required = false) @Pattern(regexp = "^BR\\d{3}$", message = "branchCode must match BR followed by 3 digits.") String branchCode,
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
