package com.hcl.rest.common;

import java.time.Instant;

/**
 * Standardized error payload supporting both JSON and XML content negotiation.
 */
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path
) {
}
