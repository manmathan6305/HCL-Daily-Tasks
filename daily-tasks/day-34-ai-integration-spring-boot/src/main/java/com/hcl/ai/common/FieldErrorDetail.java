package com.hcl.ai.common;

public record FieldErrorDetail(String field, Object rejectedValue, String message) {
}
