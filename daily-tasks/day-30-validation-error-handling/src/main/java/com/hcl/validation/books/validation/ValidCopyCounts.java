package com.hcl.validation.books.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Class-level constraint ensuring availableCopies never exceeds totalCopies.
 */
@Documented
@Constraint(validatedBy = ValidCopyCountsValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidCopyCounts {

    String message() default "availableCopies cannot exceed totalCopies.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
