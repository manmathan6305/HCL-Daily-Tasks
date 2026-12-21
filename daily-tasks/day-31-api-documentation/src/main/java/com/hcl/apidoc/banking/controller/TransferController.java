package com.hcl.apidoc.banking.controller;

import com.hcl.apidoc.banking.dto.TransferRequest;
import com.hcl.apidoc.banking.dto.TransferResponse;
import com.hcl.apidoc.banking.service.AccountService;
import com.hcl.apidoc.common.OpenApiExamples;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Smart Banking - Transfers", description = "Inter-account fund transfers with atomic balance updates")
@RestController
@RequestMapping("/api/v1/transfers")
public class TransferController {

    private final AccountService accountService;

    public TransferController(AccountService accountService) {
        this.accountService = accountService;
    }

    @Operation(
            summary = "Execute an inter-account fund transfer",
            description = "Atomically debits sourceAccountNumber and credits destinationAccountNumber, rejecting self-transfers via @DistinctTransferAccounts.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Transfer completed",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = TransferResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error (e.g. same source and destination account)",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "SameAccountError", value = OpenApiExamples.PROBLEM_TRANSFER_SAME_ACCOUNT))),
            @ApiResponse(responseCode = "404", description = "Source or destination account not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "AccountNotFound", value = OpenApiExamples.PROBLEM_NOT_FOUND_ACCOUNT))),
            @ApiResponse(responseCode = "422", description = "Inactive account or insufficient balance",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "InsufficientFunds", value = OpenApiExamples.PROBLEM_BUSINESS_RULE)))
    })
    @PostMapping
    public ResponseEntity<TransferResponse> executeTransfer(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Fund transfer payload",
                    required = true,
                    content = @Content(schema = @Schema(implementation = TransferRequest.class),
                            examples = @ExampleObject(name = "SavingsSweep", value = """
                                    {
                                      "sourceAccountNumber": "ACC10001",
                                      "destinationAccountNumber": "ACC10003",
                                      "amount": 5000.00,
                                      "remarks": "Monthly savings sweep"
                                    }
                                    """)))
            @Valid @RequestBody TransferRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.transfer(request));
    }
}
