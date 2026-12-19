package com.hcl.validation.banking.validation;

import com.hcl.validation.banking.dto.TransferRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class DistinctTransferAccountsValidator implements ConstraintValidator<DistinctTransferAccounts, TransferRequest> {

    @Override
    public boolean isValid(TransferRequest request, ConstraintValidatorContext context) {
        if (request == null || request.sourceAccountNumber() == null || request.destinationAccountNumber() == null) {
            return true;
        }
        String src = request.sourceAccountNumber().trim();
        String dest = request.destinationAccountNumber().trim();
        if (src.isEmpty() || dest.isEmpty() || !src.equalsIgnoreCase(dest)) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode("destinationAccountNumber")
                .addConstraintViolation();
        return false;
    }
}
