package com.hcl.apidoc.banking.controller;

import com.hcl.apidoc.banking.dto.AccountResponse;
import com.hcl.apidoc.banking.dto.CreateAccountRequest;
import com.hcl.apidoc.banking.dto.CreateTransactionRequest;
import com.hcl.apidoc.banking.dto.PatchAccountRequest;
import com.hcl.apidoc.banking.dto.TransactionResponse;
import com.hcl.apidoc.banking.dto.UpdateAccountRequest;
import com.hcl.apidoc.banking.model.AccountStatus;
import com.hcl.apidoc.banking.model.AccountType;
import com.hcl.apidoc.banking.model.TxnChannel;
import com.hcl.apidoc.banking.model.TxnType;
import com.hcl.apidoc.banking.service.AccountService;
import com.hcl.apidoc.common.OpenApiExamples;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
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
import java.util.List;

@Tag(name = "Smart Banking - Accounts", description = "Bank account lifecycle and nested ledger transactions")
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

    @Operation(
            summary = "List or filter bank accounts",
            description = "Returns all bank accounts matching optional customerId, branchCode, accountType, and status filters.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Accounts retrieved",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = AccountResponse.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid query parameter format",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "InvalidFilter", value = OpenApiExamples.PROBLEM_VALIDATION_ACCOUNT)))
    })
    @GetMapping
    public ResponseEntity<List<AccountResponse>> listAccounts(
            @Parameter(description = "Optional customer ID filter", example = "CUST001")
            @RequestParam(required = false) @Pattern(regexp = "^CUST\\d{3,6}$", message = "customerId must match CUST followed by 3 to 6 digits.") String customerId,
            @Parameter(description = "Optional branch code filter", example = "BR001")
            @RequestParam(required = false) @Pattern(regexp = "^BR\\d{3}$", message = "branchCode must match BR followed by 3 digits.") String branchCode,
            @Parameter(description = "Optional account product type", example = "SAVINGS")
            @RequestParam(required = false) AccountType accountType,
            @Parameter(description = "Optional operational status", example = "ACTIVE")
            @RequestParam(required = false) AccountStatus status) {
        return ResponseEntity.ok(accountService.findAccounts(customerId, branchCode, accountType, status));
    }

    @Operation(
            summary = "Get account by account number",
            description = "Retrieves details for a single Smart Banking account.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = AccountResponse.class))),
            @ApiResponse(responseCode = "400", description = "Malformed accountNumber path variable",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "BadAccountNumber", value = OpenApiExamples.PROBLEM_VALIDATION_ACCOUNT))),
            @ApiResponse(responseCode = "404", description = "Account not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "AccountNotFound", value = OpenApiExamples.PROBLEM_NOT_FOUND_ACCOUNT)))
    })
    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> getAccount(
            @Parameter(description = "Account number (ACC + >=5 digits)", example = "ACC10001", required = true)
            @PathVariable @Pattern(regexp = ACCOUNT_PATTERN, message = ACCOUNT_MSG) String accountNumber) {
        return ResponseEntity.ok(accountService.getByAccountNumber(accountNumber));
    }

    @Operation(
            summary = "Open a new bank account",
            description = "Creates a new account after enforcing product-specific minimum opening deposits via @ValidAccountOpening.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Account opened",
                    headers = @Header(name = "Location", description = "URI of the created account", schema = @Schema(type = "string")),
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = AccountResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error or minimum deposit not met",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "MinimumDepositError", value = OpenApiExamples.PROBLEM_VALIDATION_ACCOUNT)))
    })
    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Account opening request",
                    required = true,
                    content = @Content(schema = @Schema(implementation = CreateAccountRequest.class),
                            examples = {
                                    @ExampleObject(name = "FixedDeposit", value = """
                                            {
                                              "customerId": "CUST009",
                                              "branchCode": "BR001",
                                              "accountType": "FD",
                                              "initialDeposit": 25000.00,
                                              "ownerEmail": "priya.iyer@hclbank.local"
                                            }
                                            """),
                                    @ExampleObject(name = "SavingsAccount", value = """
                                            {
                                              "customerId": "CUST010",
                                              "branchCode": "BR002",
                                              "accountType": "SAVINGS",
                                              "initialDeposit": 1500.00,
                                              "ownerEmail": "arjun.menon@hclbank.local"
                                            }
                                            """)
                            }))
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
            @ApiResponse(responseCode = "200", description = "Account replaced",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = AccountResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation failure",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Account not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "AccountNotFound", value = OpenApiExamples.PROBLEM_NOT_FOUND_ACCOUNT)))
    })
    @PutMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> updateAccount(
            @Parameter(description = "Account number", example = "ACC10001", required = true)
            @PathVariable @Pattern(regexp = ACCOUNT_PATTERN, message = ACCOUNT_MSG) String accountNumber,
            @Valid @RequestBody UpdateAccountRequest request) {
        return ResponseEntity.ok(accountService.update(accountNumber, request));
    }

    @Operation(summary = "Partially update an account", description = "Updates branchCode and/or status; closing requires a zero balance.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account patched",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = AccountResponse.class))),
            @ApiResponse(responseCode = "400", description = "Empty patch or invalid branchCode",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Account not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "AccountNotFound", value = OpenApiExamples.PROBLEM_NOT_FOUND_ACCOUNT))),
            @ApiResponse(responseCode = "422", description = "Cannot close account with non-zero balance",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "CloseNonZeroError", value = OpenApiExamples.PROBLEM_BUSINESS_RULE)))
    })
    @PatchMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> patchAccount(
            @Parameter(description = "Account number", example = "ACC10001", required = true)
            @PathVariable @Pattern(regexp = ACCOUNT_PATTERN, message = ACCOUNT_MSG) String accountNumber,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Partial fields to update",
                    required = true,
                    content = @Content(schema = @Schema(implementation = PatchAccountRequest.class),
                            examples = @ExampleObject(name = "MoveBranch", value = """
                                    {
                                      "branchCode": "BR002"
                                    }
                                    """)))
            @Valid @RequestBody PatchAccountRequest request) {
        return ResponseEntity.ok(accountService.patch(accountNumber, request));
    }

    @Operation(summary = "Delete a zero-balance account", description = "Deletes an account if its balance is zero.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Account deleted"),
            @ApiResponse(responseCode = "400", description = "Invalid accountNumber format",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Account not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "AccountNotFound", value = OpenApiExamples.PROBLEM_NOT_FOUND_ACCOUNT))),
            @ApiResponse(responseCode = "422", description = "Cannot delete account with positive balance",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "NonZeroBalance", value = OpenApiExamples.PROBLEM_BUSINESS_RULE)))
    })
    @DeleteMapping("/{accountNumber}")
    public ResponseEntity<Void> deleteAccount(
            @Parameter(description = "Account number", example = "ACC10004", required = true)
            @PathVariable @Pattern(regexp = ACCOUNT_PATTERN, message = ACCOUNT_MSG) String accountNumber) {
        accountService.delete(accountNumber);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "List account ledger transactions", description = "Returns chronological transactions for an account, optionally filtered by txnType and channel.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transactions retrieved",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = TransactionResponse.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid accountNumber or query filter",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Account not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "AccountNotFound", value = OpenApiExamples.PROBLEM_NOT_FOUND_ACCOUNT)))
    })
    @GetMapping("/{accountNumber}/transactions")
    public ResponseEntity<List<TransactionResponse>> listAccountTransactions(
            @Parameter(description = "Account number", example = "ACC10001", required = true)
            @PathVariable @Pattern(regexp = ACCOUNT_PATTERN, message = ACCOUNT_MSG) String accountNumber,
            @Parameter(description = "Optional transaction type filter", example = "CREDIT")
            @RequestParam(required = false) TxnType txnType,
            @Parameter(description = "Optional payment channel filter", example = "NEFT")
            @RequestParam(required = false) TxnChannel channel) {
        return ResponseEntity.ok(accountService.listTransactions(accountNumber, txnType, channel));
    }

    @Operation(summary = "Post a transaction to an account", description = "Records a CREDIT or DEBIT entry on an ACTIVE account and updates the ledger balance.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Transaction posted",
                    headers = @Header(name = "Location", description = "URI of the recorded transaction", schema = @Schema(type = "string")),
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = TransactionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid payload or negative/zero amount",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Account not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "AccountNotFound", value = OpenApiExamples.PROBLEM_NOT_FOUND_ACCOUNT))),
            @ApiResponse(responseCode = "422", description = "Dormant/frozen account or insufficient funds",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "OverdraftOrDormant", value = OpenApiExamples.PROBLEM_BUSINESS_RULE)))
    })
    @PostMapping("/{accountNumber}/transactions")
    public ResponseEntity<TransactionResponse> recordTransaction(
            @Parameter(description = "Account number", example = "ACC10001", required = true)
            @PathVariable @Pattern(regexp = ACCOUNT_PATTERN, message = ACCOUNT_MSG) String accountNumber,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Transaction request",
                    required = true,
                    content = @Content(schema = @Schema(implementation = CreateTransactionRequest.class),
                            examples = @ExampleObject(name = "UpiDebit", value = """
                                    {
                                      "txnType": "DEBIT",
                                      "channel": "UPI",
                                      "amount": 2500.00,
                                      "description": "Utility bill payment"
                                    }
                                    """)))
            @Valid @RequestBody CreateTransactionRequest request) {
        TransactionResponse created = accountService.recordTransaction(accountNumber, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{transactionId}")
                .buildAndExpand(created.transactionId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
}
