package com.hcl.validation.books.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom Bean Validation annotation checking ISBN-10 or ISBN-13 format and checksum.
 */
@Documented
@Constraint(validatedBy = ValidIsbnValidator.class)
@Target({ ElementType.FIELD, ElementType.RECORD_COMPONENT, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidIsbn {

    String message() default "Invalid ISBN-10 or ISBN-13 format or check digit.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
