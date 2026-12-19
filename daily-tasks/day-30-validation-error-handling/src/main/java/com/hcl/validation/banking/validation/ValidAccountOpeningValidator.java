package com.hcl.validation.banking.validation;

import com.hcl.validation.banking.dto.CreateAccountRequest;
import com.hcl.validation.banking.model.AccountType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Enforces account-type minimum opening balances:
 * SAVINGS >= 500.00, CURRENT >= 5000.00, SALARY >= 0.00, FD >= 10000.00.
 */
public class ValidAccountOpeningValidator implements ConstraintValidator<ValidAccountOpening, CreateAccountRequest> {

    private static final Map<AccountType, BigDecimal> MIN_DEPOSITS = Map.of(
            AccountType.SAVINGS, new BigDecimal("500.00"),
            AccountType.CURRENT, new BigDecimal("5000.00"),
            AccountType.SALARY, BigDecimal.ZERO,
            AccountType.FD, new BigDecimal("10000.00")
    );

    @Override
    public boolean isValid(CreateAccountRequest request, ConstraintValidatorContext context) {
        if (request == null || request.accountType() == null || request.initialDeposit() == null) {
            return true;
        }
        BigDecimal requiredMin = MIN_DEPOSITS.getOrDefault(request.accountType(), BigDecimal.ZERO);
        if (request.initialDeposit().compareTo(requiredMin) >= 0) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(
                        request.accountType() + " accounts require an initialDeposit of at least " + requiredMin + ".")
                .addPropertyNode("initialDeposit")
                .addConstraintViolation();
        return false;
    }
}
