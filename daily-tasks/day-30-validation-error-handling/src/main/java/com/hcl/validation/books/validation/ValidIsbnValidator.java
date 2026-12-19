package com.hcl.validation.books.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validates ISBN-10 (mod-11 check digit) and ISBN-13 (mod-10 check digit) after stripping hyphens/spaces.
 */
public class ValidIsbnValidator implements ConstraintValidator<ValidIsbn, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            // Let @NotBlank report empty/null so duplicate error messages are avoided.
            return true;
        }
        String digits = value.replaceAll("[\\s-]+", "");
        if (digits.length() == 10) {
            return isValidIsbn10(digits);
        }
        if (digits.length() == 13) {
            return isValidIsbn13(digits);
        }
        return false;
    }

    private boolean isValidIsbn10(String s) {
        int sum = 0;
        for (int i = 0; i < 9; i++) {
            char c = s.charAt(i);
            if (!Character.isDigit(c)) {
                return false;
            }
            sum += (c - '0') * (10 - i);
        }
        char last = Character.toUpperCase(s.charAt(9));
        if (last == 'X') {
            sum += 10;
        } else if (Character.isDigit(last)) {
            sum += (last - '0');
        } else {
            return false;
        }
        return sum % 11 == 0;
    }

    private boolean isValidIsbn13(String s) {
        int sum = 0;
        for (int i = 0; i < 13; i++) {
            char c = s.charAt(i);
            if (!Character.isDigit(c)) {
                return false;
            }
            int digit = c - '0';
            sum += (i % 2 == 0) ? digit : digit * 3;
        }
        return sum % 10 == 0;
    }
}
