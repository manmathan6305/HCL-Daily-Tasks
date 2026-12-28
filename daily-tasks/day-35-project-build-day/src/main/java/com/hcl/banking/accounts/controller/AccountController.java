package com.hcl.banking.accounts.controller;

import com.hcl.banking.accounts.dto.AccountResponse;
import com.hcl.banking.accounts.dto.CreateAccountRequest;
import com.hcl.banking.accounts.dto.CreateTransactionRequest;
import com.hcl.banking.accounts.dto.PatchAccountRequest;
import com.hcl.banking.accounts.dto.TransactionResponse;
import com.hcl.banking.accounts.dto.UpdateAccountRequest;
import com.hcl.banking.accounts.model.AccountStatus;
import com.hcl.banking.accounts.model.AccountType;
import com.hcl.banking.accounts.model.TxnChannel;
import com.hcl.banking.accounts.model.TxnType;
import com.hcl.banking.accounts.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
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

@Tag(name = "Accounts", description = "Account lifecycle and nested ledger transactions")
@Validated
@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private static final String ACCOUNT_PATTERN = "^ACC\\d{5,}$";
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @Operation(summary = "List or filter accounts (paginated)", description = "Returns paginated accounts with JOIN FETCH on customer and branch (no N+1).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of accounts retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid filter", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping(produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<Page<AccountResponse>> listAccounts(
            @Parameter(example = "CUST001") @RequestParam(required = false) @Pattern(regexp = "^CUST\\d{3,6}$") String customerId,
            @Parameter(example = "BR001") @RequestParam(required = false) @Pattern(regexp = "^BR\\d{3}$") String branchCode,
            @RequestParam(required = false) AccountType accountType,
            @RequestParam(required = false) AccountStatus status,
            @PageableDefault(size = 5, sort = "balance", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(accountService.listAccountsPaged(customerId, branchCode, accountType, status, pageable));
    }

    @Operation(summary = "Get account by account number", description = "Supports JSON and XML negotiation via Accept header.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account found"),
            @ApiResponse(responseCode = "400", description = "Invalid accountNumber format", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Account not found", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping(value = "/{accountNumber}", produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<AccountResponse> getAccount(
            @Parameter(example = "ACC10001") @PathVariable @Pattern(regexp = ACCOUNT_PATTERN) String accountNumber) {
        return ResponseEntity.ok(accountService.getByAccountNumber(accountNumber));
    }

    @Operation(summary = "Open a new bank account", description = "Validates minimum opening deposit per AccountType (@ValidAccountOpening) and persists via JPA.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Account created with Location header"),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Customer or branch not found", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping(consumes = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE },
            produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<AccountResponse> createAccount(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(schema = @Schema(implementation = CreateAccountRequest.class),
                            examples = @ExampleObject(name = "OpenFdAccount", value = """
                                    {"customerId":"CUST009","branchCode":"BR001","accountType":"FD","initialDeposit":25000.00,"ownerEmail":"priya.iyer@hclbank.local"}
                                    """)))
            @Valid @RequestBody CreateAccountRequest request) {
        AccountResponse created = accountService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{accountNumber}")
                .buildAndExpand(created.accountNumber())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Replace an existing account", description = "Full PUT update of branchCode, accountType, and status.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account updated"),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Account or branch not found", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping(value = "/{accountNumber}",
            consumes = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE },
            produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<AccountResponse> updateAccount(
            @PathVariable @Pattern(regexp = ACCOUNT_PATTERN) String accountNumber,
            @Valid @RequestBody UpdateAccountRequest request) {
        return ResponseEntity.ok(accountService.update(accountNumber, request));
    }

    @Operation(summary = "Partially update an account", description = "Partial PATCH update of branchCode and/or status.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account patched"),
            @ApiResponse(responseCode = "400", description = "Invalid PATCH payload", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Account not found", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "422", description = "Cannot close non-zero balance account", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PatchMapping(value = "/{accountNumber}",
            consumes = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE },
            produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<AccountResponse> patchAccount(
            @PathVariable @Pattern(regexp = ACCOUNT_PATTERN) String accountNumber,
            @Valid @RequestBody PatchAccountRequest request) {
        return ResponseEntity.ok(accountService.patch(accountNumber, request));
    }

    @Operation(summary = "Delete a zero-balance account", description = "Deletes an account when balance is zero and returns 204 No Content.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Account deleted"),
            @ApiResponse(responseCode = "404", description = "Account not found", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "422", description = "Non-zero balance cannot be deleted", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping("/{accountNumber}")
    public ResponseEntity<Void> deleteAccount(@PathVariable @Pattern(regexp = ACCOUNT_PATTERN) String accountNumber) {
        accountService.delete(accountNumber);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "List account ledger transactions (paginated)", description = "Returns paginated transactions for an account.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transactions page retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid accountNumber or query filter", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Account not found", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping(value = "/{accountNumber}/transactions", produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<Page<TransactionResponse>> listAccountTransactions(
            @PathVariable @Pattern(regexp = ACCOUNT_PATTERN) String accountNumber,
            @RequestParam(required = false) TxnType txnType,
            @RequestParam(required = false) TxnChannel channel,
            @PageableDefault(size = 5, sort = "txnTimestamp", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(accountService.listTransactionsPaged(accountNumber, txnType, channel, pageable));
    }

    @Operation(summary = "Post a ledger transaction", description = "Records a CREDIT or DEBIT transaction on an ACTIVE account.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Transaction posted"),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "422", description = "Dormant account or overdraft", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping(value = "/{accountNumber}/transactions",
            consumes = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE },
            produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<TransactionResponse> recordTransaction(
            @PathVariable @Pattern(regexp = ACCOUNT_PATTERN) String accountNumber,
            @Valid @RequestBody CreateTransactionRequest request) {
        TransactionResponse created = accountService.recordTransaction(accountNumber, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{transactionId}")
                .buildAndExpand(created.transactionId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
}
