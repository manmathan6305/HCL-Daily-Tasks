package com.hcl.validation.banking.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Cross-field Bean Validation constraint verifying minimum opening deposit per AccountType.
 */
@Documented
@Constraint(validatedBy = ValidAccountOpeningValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidAccountOpening {

    String message() default "initialDeposit does not meet the minimum required for this accountType.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
