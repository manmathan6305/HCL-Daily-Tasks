package com.hcl.validation.common;

/**
 * Structured field or cross-field error entry attached to RFC 7807 ProblemDetail responses.
 */
public record FieldErrorDetail(
        String field,
        Object rejectedValue,
        String message
) {
}
