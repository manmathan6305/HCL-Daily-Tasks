package com.hcl.rest.common;

import java.time.Instant;

/**
 * Standardized error payload returned across all REST endpoints.
 */
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path
) {
}
