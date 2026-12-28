package com.hcl.banking.accounts.controller;

import com.hcl.banking.accounts.dto.AccountResponse;
import com.hcl.banking.accounts.model.AccountStatus;
import com.hcl.banking.accounts.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

@Tag(name = "Customers", description = "Customer-scoped account portfolio endpoints")
@Validated
@RestController
@RequestMapping("/api/v1/customers/{customerId}/accounts")
public class CustomerAccountsController {

    private final AccountService accountService;

    public CustomerAccountsController(AccountService accountService) {
        this.accountService = accountService;
    }

    @Operation(summary = "List accounts for a customer (paginated)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Customer accounts page retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid customerId pattern", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Customer not found", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping(produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<Page<AccountResponse>> listCustomerAccounts(
            @PathVariable @Pattern(regexp = "^CUST\\d{3,6}$") String customerId,
            @RequestParam(required = false) AccountStatus status,
            @PageableDefault(size = 5, sort = "accountNumber") Pageable pageable) {
        return ResponseEntity.ok(accountService.listAccountsPaged(customerId, null, null, status, pageable));
    }

    @Operation(summary = "Get active balance summary for a customer")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Active balance summary retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid customerId pattern", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Customer not found", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping(value = "/summary", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> getCustomerBalanceSummary(
            @PathVariable @Pattern(regexp = "^CUST\\d{3,6}$") String customerId) {
        BigDecimal totalActive = accountService.getCustomerActiveTotalBalance(customerId);
        return ResponseEntity.ok(Map.of(
                "customerId", customerId.toUpperCase(),
                "totalActiveBalance", totalActive
        ));
    }
}
