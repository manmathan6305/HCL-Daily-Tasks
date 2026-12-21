package com.hcl.apidoc.common;

/**
 * Reusable RFC 7807 ProblemDetail JSON examples for @ApiResponse annotations.
 */
public final class OpenApiExamples {

    private OpenApiExamples() {
    }

    public static final String PROBLEM_VALIDATION_BOOK = """
            {
              "type": "https://api.hcl-banking.local/problems/validation-error",
              "title": "Validation Failed",
              "status": 400,
              "detail": "One or more request fields failed validation.",
              "instance": "/api/v1/books",
              "timestamp": "2026-12-21T04:00:00Z",
              "fieldErrors": [
                {
                  "field": "isbn",
                  "rejectedValue": "978-0134685990",
                  "message": "Invalid ISBN-10 or ISBN-13 format or check digit."
                }
              ]
            }
            """;

    public static final String PROBLEM_NOT_FOUND_BOOK = """
            {
              "type": "https://api.hcl-banking.local/problems/resource-not-found",
              "title": "Resource Not Found",
              "status": 404,
              "detail": "Book not found with id=9999",
              "instance": "/api/v1/books/9999",
              "timestamp": "2026-12-21T04:00:00Z"
            }
            """;

    public static final String PROBLEM_CONFLICT_BOOK = """
            {
              "type": "https://api.hcl-banking.local/problems/resource-conflict",
              "title": "Resource Conflict",
              "status": 409,
              "detail": "ISBN already exists: 978-0000000019",
              "instance": "/api/v1/books",
              "timestamp": "2026-12-21T04:00:00Z"
            }
            """;

    public static final String PROBLEM_VALIDATION_ACCOUNT = """
            {
              "type": "https://api.hcl-banking.local/problems/validation-error",
              "title": "Validation Failed",
              "status": 400,
              "detail": "One or more request fields failed validation.",
              "instance": "/api/v1/accounts",
              "timestamp": "2026-12-21T04:00:00Z",
              "fieldErrors": [
                {
                  "field": "initialDeposit",
                  "rejectedValue": 5000.00,
                  "message": "FD accounts require an initialDeposit of at least 10000.00."
                }
              ]
            }
            """;

    public static final String PROBLEM_NOT_FOUND_ACCOUNT = """
            {
              "type": "https://api.hcl-banking.local/problems/resource-not-found",
              "title": "Resource Not Found",
              "status": 404,
              "detail": "Account not found: ACC99999",
              "instance": "/api/v1/accounts/ACC99999",
              "timestamp": "2026-12-21T04:00:00Z"
            }
            """;

    public static final String PROBLEM_BUSINESS_RULE = """
            {
              "type": "https://api.hcl-banking.local/problems/business-rule-violation",
              "title": "Business Rule Violation",
              "status": 422,
              "detail": "Insufficient funds in account ACC10001 for debit of 900000.00",
              "instance": "/api/v1/accounts/ACC10001/transactions",
              "timestamp": "2026-12-21T04:00:00Z"
            }
            """;

    public static final String PROBLEM_TRANSFER_SAME_ACCOUNT = """
            {
              "type": "https://api.hcl-banking.local/problems/validation-error",
              "title": "Validation Failed",
              "status": 400,
              "detail": "One or more request fields failed validation.",
              "instance": "/api/v1/transfers",
              "timestamp": "2026-12-21T04:00:00Z",
              "fieldErrors": [
                {
                  "field": "destinationAccountNumber",
                  "rejectedValue": null,
                  "message": "Destination account must differ from source account."
                }
              ]
            }
            """;
}
