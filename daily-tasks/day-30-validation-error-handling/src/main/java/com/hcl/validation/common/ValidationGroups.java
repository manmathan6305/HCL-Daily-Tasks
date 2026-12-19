package com.hcl.validation.common;

/**
 * Marker interfaces for Bean Validation groups (create vs update constraints).
 */
public final class ValidationGroups {
    private ValidationGroups() {
    }

    public interface OnCreate {
    }

    public interface OnUpdate {
    }
}
