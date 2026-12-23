package com.hcl.jpapart2.common;

public record FieldErrorDetail(String field, Object rejectedValue, String message) {
}
