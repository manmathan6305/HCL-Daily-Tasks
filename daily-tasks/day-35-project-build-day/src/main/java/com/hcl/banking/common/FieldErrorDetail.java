package com.hcl.banking.common;

public record FieldErrorDetail(String field, Object rejectedValue, String message) {
}
