# Day 25 Project Task: Smart Banking & Financial Ledger — Bean & DI Architecture Plan

## 1. Overview
This plan maps the **Smart Banking & Financial Ledger** domain (`branches`, `bank_customers`, `bank_accounts`, `account_transactions` from Day 24) to a Spring IoC bean architecture using **constructor injection only**, clear stereotype layering (`@Service`, `@Repository`, `@Component`, `@Configuration`), and explicit strategy disambiguation (`@Primary` / `@Qualifier`).

---

## 2. Planned Beans Inventory & Injection Graph

### A. Configuration & Infrastructure Beans (`@Configuration` / `@Bean`)
| Bean Name / Type | Definition Style | Scope | Dependencies Injected (Constructor) | Purpose |
| :--- | :--- | :--- | :--- | :--- |
| `BankingClockConfig#systemClock` | `@Bean` in `@Configuration` | `singleton` | None | Deterministic `java.time.Clock` for transaction timestamps & SLA checks |
| `LedgerPolicyConfig#ledgerMapper` | `@Bean` in `@Configuration` | `singleton` | None | Shared mapping/formatting utility for ledger references |

### B. Strategy Beans (`@Component` with `@Primary` / `@Qualifier`)
| Interface | Implementation Bean | Qualifier / Primary | Scope | Injected Dependencies | Purpose |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `TransferFeeStrategy` | `NeftFeeStrategy` | `@Primary` (`"neftFeeStrategy"`) | `singleton` | `BankingServiceProperties` | Default zero/slab fee calculation for NEFT transfers |
| `TransferFeeStrategy` | `ImpsFeeStrategy` | `@Qualifier("impsFeeStrategy")` | `singleton` | `BankingServiceProperties` | Instant settlement surcharge calculation for IMPS |
| `TransferFeeStrategy` | `UpiFeeStrategy` | `@Qualifier("upiFeeStrategy")` | `singleton` | `BankingServiceProperties` | Zero-fee retail UPI transfer rules |
| `NotificationSender` | `EmailNotificationSender` | `@Primary` (`"emailSender"`) | `singleton` | `NotificationFormatter` | Transaction confirmation emails |
| `NotificationSender` | `SmsNotificationSender` | `@Qualifier("smsSender")` | `singleton` | `NotificationFormatter` | High-priority OTP and debit SMS alerts |

### C. Repository Beans (`@Repository`)
| Bean Class | Scope | Constructor Dependencies | Purpose |
| :--- | :--- | :--- | :--- |
| `InMemoryBranchRepository` | `singleton` | None (in-memory `ConcurrentHashMap`) | Branch lookup by `branch_code` and `ifsc_code` |
| `InMemoryCustomerRepository` | `singleton` | None | Customer KYC profile lookup and referral validation |
| `InMemoryAccountRepository` | `singleton` | None | Account CRUD, balance state, and status filtering |
| `InMemoryTransactionRepository` | `singleton` | None | Immutable financial ledger append & statement queries |

### D. Service Beans (`@Service`)
| Bean Class | Scope | Constructor-Injected Dependencies | Purpose |
| :--- | :--- | :--- | :--- |
| `AccountService` | `singleton` | `InMemoryAccountRepository`, `InMemoryCustomerRepository`, `InMemoryBranchRepository`, `Clock` | Open/close accounts, freeze/unfreeze status, portfolio retrieval |
| `TransferOrchestrationService` | `singleton` | `InMemoryAccountRepository`, `InMemoryTransactionRepository`, `TransferFeeStrategy` (`@Primary`), `Map<String, TransferFeeStrategy>` (strategy lookup by channel), `NotificationSender` (`@Qualifier("smsSender")`), `Clock` | Atomic debit/credit validation, fee calculation, ledger entry creation, SMS alert |
| `StatementReportService` | `singleton` | `InMemoryTransactionRepository`, `InMemoryAccountRepository` | Account statement pagination and branch liquidity summary |

### E. Per-Request / Prototype Beans (`@Scope("prototype")`)
| Bean Class | Scope | Constructor Dependencies | Purpose |
| :--- | :--- | :--- | :--- |
| `TransferExecutionContext` | `prototype` | None | Per-transfer correlation ID, step trace, and timing audit (never shared across concurrent requests) |

---

## 3. Constructor Injection Rules Enforced
1. **Zero field injection (`@Autowired` on fields forbidden)** and **zero setter injection**.
2. Every `@Service` and `@Component` declares `private final` dependencies assigned via a single public constructor.
3. Strategy selection uses `Map<String, TransferFeeStrategy>` or `@Qualifier` so adding a new rail (e.g., `RTGS`) requires adding one `@Component` bean with zero edits to existing callers.
