package com.hcl.apidoc.banking.controller;

import com.hcl.apidoc.banking.dto.AccountResponse;
import com.hcl.apidoc.banking.model.AccountStatus;
import com.hcl.apidoc.banking.service.AccountService;
import com.hcl.apidoc.common.OpenApiExamples;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Smart Banking - Customers", description = "Customer-scoped account lookups")
@Validated
@RestController
@RequestMapping("/api/v1/customers/{customerId}/accounts")
public class CustomerAccountsController {

    private final AccountService accountService;

    public CustomerAccountsController(AccountService accountService) {
        this.accountService = accountService;
    }

    @Operation(
            summary = "List accounts owned by a customer",
            description = "Returns all Smart Banking accounts belonging to the given customerId, optionally filtered by status.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Customer accounts retrieved",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = AccountResponse.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid customerId pattern",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "InvalidCustomerId", value = OpenApiExamples.PROBLEM_VALIDATION_ACCOUNT))),
            @ApiResponse(responseCode = "404", description = "Customer has no accounts",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "CustomerNotFound", value = OpenApiExamples.PROBLEM_NOT_FOUND_ACCOUNT)))
    })
    @GetMapping
    public ResponseEntity<List<AccountResponse>> listCustomerAccounts(
            @Parameter(description = "Customer identifier (CUST + 3-6 digits)", example = "CUST001", required = true)
            @PathVariable @Pattern(regexp = "^CUST\\d{3,6}$", message = "customerId must match CUST followed by 3 to 6 digits.") String customerId,
            @Parameter(description = "Optional operational status filter", example = "ACTIVE")
            @RequestParam(required = false) AccountStatus status) {
        return ResponseEntity.ok(accountService.findByCustomerId(customerId, status));
    }
}
