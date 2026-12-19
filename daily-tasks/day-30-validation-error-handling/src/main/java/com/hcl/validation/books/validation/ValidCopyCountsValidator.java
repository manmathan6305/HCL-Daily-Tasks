package com.hcl.validation.books.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ValidCopyCountsValidator implements ConstraintValidator<ValidCopyCounts, CopyCountAware> {

    @Override
    public boolean isValid(CopyCountAware target, ConstraintValidatorContext context) {
        if (target == null || target.totalCopies() == null || target.availableCopies() == null) {
            return true;
        }
        if (target.availableCopies() <= target.totalCopies()) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode("availableCopies")
                .addConstraintViolation();
        return false;
    }
}
