# Final Project Schema Normalisation Audit (0NF -> 3NF)

## 1. Normalisation Verification Across All 4 Tables

| Table | Primary Key | 1NF (Atomic + PK) | 2NF (No Partial Dependencies) | 3NF (No Transitive Dependencies) |
| :--- | :--- | :--- | :--- | :--- |
| **`branches`** | `branch_code` | Scalar `branch_name`, `city`, `ifsc_code`, `region` | Single-column PK (`branch_code`) | All non-key columns depend strictly on `branch_code` |
| **`bank_customers`** | `customer_id` | Scalar contact/KYC columns + self-FK `referred_by` | Single-column PK (`customer_id`) | No non-key column determines another non-key attribute |
| **`bank_accounts`** | `account_number` | Single account per row (`account_type`, `balance`, `status`) | Single-column PK (`account_number`) | Branch metadata (`branch_name`, `city`, `ifsc_code`, `region`) extracted to `branches` via `branch_code` FK |
| **`account_transactions`** | `transaction_id` | Atomic ledger entry (`txn_type`, `channel`, `amount`, `balance_after`) | Single-column PK (`transaction_id`) | Account owner & branch attributes stay normalized in `bank_accounts` & `branches` |

---

## 2. Why `branches` Was Extracted for Final 3NF Compliance
If `branch_name`, `branch_city`, and `ifsc_code` were stored directly inside `bank_accounts`:
- **Transitive Dependency:** `account_number -> branch_code -> (branch_name, ifsc_code, region)`.
- **Update Anomaly:** Renaming a branch or changing an IFSC code would require updating thousands of account rows inconsistently.
- **Insertion Anomaly:** Opening a new branch (`BR-GOA1`) before any customer opens an account there would be impossible.
- **Deletion Anomaly:** Closing the last account at a branch would erase the branch record itself.

Extracting `branches` resolves all three anomalies cleanly and enables `Q3` (`LEFT JOIN` preserving `BR-GOA1` with `0` active accounts).
