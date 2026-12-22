package com.hcl.jpa.common;

public record FieldErrorDetail(String field, Object rejectedValue, String message) {
}
