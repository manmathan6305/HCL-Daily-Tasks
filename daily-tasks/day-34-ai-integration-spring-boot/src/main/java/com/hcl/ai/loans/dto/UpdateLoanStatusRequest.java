package com.hcl.ai.loans.dto;

import com.hcl.ai.loans.model.LoanStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateLoanStatusRequest(
        @NotNull LoanStatus status
) {
}
