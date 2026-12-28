package com.hcl.ai.loans.controller;

import com.hcl.ai.loans.dto.CreateLoanRequest;
import com.hcl.ai.loans.dto.LoanResponse;
import com.hcl.ai.loans.dto.UpdateLoanStatusRequest;
import com.hcl.ai.loans.model.LoanStatus;
import com.hcl.ai.loans.service.LoanService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
@RequestMapping("/api/v1")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping("/loans")
    public ResponseEntity<Page<LoanResponse>> listLoans(
            @RequestParam(required = false) @Pattern(regexp = "^CUST\\d{3,6}$") String customerId,
            @RequestParam(required = false) LoanStatus status,
            @PageableDefault(size = 5, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(loanService.listLoansPaged(customerId, status, pageable));
    }

    @GetMapping("/loans/{loanId}")
    public ResponseEntity<LoanResponse> getLoan(
            @PathVariable @Pattern(regexp = "^LN\\d{4,}$") String loanId) {
        return ResponseEntity.ok(loanService.getByLoanId(loanId));
    }

    @GetMapping("/customers/{customerId}/loans")
    public ResponseEntity<Page<LoanResponse>> listCustomerLoans(
            @PathVariable @Pattern(regexp = "^CUST\\d{3,6}$") String customerId,
            @RequestParam(required = false) LoanStatus status,
            @PageableDefault(size = 5, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(loanService.listLoansPaged(customerId, status, pageable));
    }

    @PostMapping("/loans")
    public ResponseEntity<LoanResponse> applyForLoan(@Valid @RequestBody CreateLoanRequest request) {
        LoanResponse created = loanService.apply(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{loanId}")
                .buildAndExpand(created.loanId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PatchMapping("/loans/{loanId}")
    public ResponseEntity<LoanResponse> updateLoanStatus(
            @PathVariable @Pattern(regexp = "^LN\\d{4,}$") String loanId,
            @Valid @RequestBody UpdateLoanStatusRequest request) {
        return ResponseEntity.ok(loanService.updateStatus(loanId, request));
    }
}
