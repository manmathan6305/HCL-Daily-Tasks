package com.hcl.validation.banking.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Class-level constraint ensuring a transfer's source and destination accounts differ.
 */
@Documented
@Constraint(validatedBy = DistinctTransferAccountsValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface DistinctTransferAccounts {

    String message() default "Destination account must differ from source account.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
