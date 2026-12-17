# Day 27 Project Task: Smart Banking & Financial Ledger — Full REST API Design Table

Extending the Day 24 3NF Smart Banking schema (`branches`, `bank_customers`, `bank_accounts`, `account_transactions`) and Day 26 `banking-service` skeleton, every endpoint below follows `/api/v1` path versioning, plural resource nouns, max 2-level nesting, stateless auth (`Authorization: Bearer <jwt>`), and strict HTTP status codes.

---

## 1. Full Project API Design Table

| Resource | Method | URL | Request Params / Body | Response DTO | Success Status | Error Statuses | Safe / Idempotent |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| Branches | `GET` | `/api/v1/branches` | Query: `region`, `city` | `List<BranchResponse>` | `200 OK` | `400`, `401`, `500` | Safe / Idempotent |
| Branches | `GET` | `/api/v1/branches/{branchCode}` | Path: `branchCode` | `BranchResponse` | `200 OK` | `401`, `404`, `500` | Safe / Idempotent |
| Branches | `POST` | `/api/v1/branches` | Body: `CreateBranchRequest` | `BranchResponse` + `Location` | `201 Created` | `400`, `401`, `403`, `409`, `422` | Unsafe / Non-idempotent |
| Customers | `GET` | `/api/v1/customers` | Query: `city`, `kycStatus`, `page`, `size` | `PageResponse<CustomerResponse>` | `200 OK` | `400`, `401`, `403`, `500` | Safe / Idempotent |
| Customers | `GET` | `/api/v1/customers/{customerId}` | Path: `customerId` | `CustomerResponse` | `200 OK` | `401`, `403`, `404` | Safe / Idempotent |
| Customers | `POST` | `/api/v1/customers` | Body: `CreateCustomerRequest` | `CustomerResponse` + `Location` | `201 Created` | `400`, `401`, `409`, `422` | Unsafe / Non-idempotent |
| Customers | `PUT` | `/api/v1/customers/{customerId}` | Path: `customerId`, Body: `UpdateCustomerRequest` | `CustomerResponse` | `200 OK` | `400`, `401`, `403`, `404`, `409`, `422` | Unsafe / Idempotent |
| Customers | `PATCH` | `/api/v1/customers/{customerId}` | Path: `customerId`, Body: `PatchKycStatusRequest` | `CustomerResponse` | `200 OK` | `400`, `401`, `403`, `404`, `422` | Unsafe / Idempotent* |
| Accounts | `GET` | `/api/v1/accounts` | Query: `customerId`, `branchCode`, `accountType`, `status` | `List<AccountResponse>` | `200 OK` | `400`, `401`, `403`, `500` | Safe / Idempotent |
| Accounts | `GET` | `/api/v1/accounts/{accountNumber}` | Path: `accountNumber` | `AccountResponse` | `200 OK` | `401`, `403`, `404` | Safe / Idempotent |
| Accounts | `GET` | `/api/v1/customers/{customerId}/accounts` | Path: `customerId`, Query: `status` | `List<AccountResponse>` | `200 OK` | `401`, `403`, `404` | Safe / Idempotent |
| Accounts | `POST` | `/api/v1/accounts` | Body: `CreateAccountRequest` | `AccountResponse` + `Location` | `201 Created` | `400`, `401`, `403`, `404`, `409`, `422` | Unsafe / Non-idempotent |
| Accounts | `PUT` | `/api/v1/accounts/{accountNumber}` | Path: `accountNumber`, Body: `UpdateAccountRequest` | `AccountResponse` | `200 OK` | `400`, `401`, `403`, `404`, `422` | Unsafe / Idempotent |
| Accounts | `PATCH` | `/api/v1/accounts/{accountNumber}` | Path: `accountNumber`, Body: `PatchAccountStatusRequest` | `AccountResponse` | `200 OK` | `400`, `401`, `403`, `404`, `409`, `422` | Unsafe / Idempotent* |
| Accounts | `DELETE` | `/api/v1/accounts/{accountNumber}` | Path: `accountNumber` | Empty body | `204 No Content` | `401`, `403`, `404`, `409` | Unsafe / Idempotent |
| Transactions | `GET` | `/api/v1/accounts/{accountNumber}/transactions` | Path: `accountNumber`, Query: `txnType`, `channel`, `from`, `to` | `List<TransactionResponse>` | `200 OK` | `400`, `401`, `403`, `404` | Safe / Idempotent |
| Transfers | `POST` | `/api/v1/transfers` | Header: `Idempotency-Key`, Body: `CreateTransferRequest` | `TransferReceiptResponse` + `Location` | `201 Created` | `400`, `401`, `403`, `404`, `409`, `422` | Unsafe / Key-Idempotent |
| Transfers | `GET` | `/api/v1/transfers/{transferId}` | Path: `transferId` | `TransferReceiptResponse` | `200 OK` | `401`, `403`, `404` | Safe / Idempotent |

---

## 2. Sample Request / Response Contracts

### Create Account (`POST /api/v1/accounts`)
**Request:**
```json
{
  "customerId": "CUST001",
  "branchCode": "BR001",
  "accountType": "SAVINGS",
  "initialDeposit": 15000.00
}
```
**Response (`201 Created`, `Location: /api/v1/accounts/ACC10016`):**
```json
{
  "accountNumber": "ACC10016",
  "customerId": "CUST001",
  "branchCode": "BR001",
  "accountType": "SAVINGS",
  "balance": 15000.00,
  "status": "ACTIVE",
  "openedDate": "2026-12-17"
}
```

### Execute Transfer (`POST /api/v1/transfers`)
**Request:**
```json
{
  "sourceAccountNumber": "ACC10001",
  "targetAccountNumber": "ACC10002",
  "channel": "NEFT",
  "amount": 2500.00,
  "description": "Invoice #INV-409 settlement"
}
```
**Error (`409 Conflict` when source account is `FROZEN` or balance insufficient):**
```json
{
  "status": 409,
  "error": "Conflict",
  "message": "Insufficient funds in account ACC10001 for transfer of 2500.00.",
  "path": "/api/v1/transfers"
}
```
