# Bean Scopes, Lifecycle Callbacks & Configuration Styles

## 1. Stereotype Annotations vs `@Bean` in `@Configuration`
- **Stereotype Annotations (`@Component`, `@Service`, `@Repository`)**:
  - Applied directly to classes we own and discovered via `@ComponentScan`.
  - `@Service` marks business orchestration (`NotificationDispatcher`).
  - `@Repository` marks persistence/data access (`NotificationAuditRepository`) and enables Spring exception translation.
- **`@Bean` inside `@Configuration`**:
  - Used when we need programmatic instantiation, third-party library classes we cannot annotate, or custom construction parameters (e.g., `NotificationLabConfig#notificationFormatter()`).
  - `@Configuration` proxies `@Bean` methods via CGLIB so inter-bean method calls respect singleton semantics.

---

## 2. Bean Scopes: `singleton` vs `prototype`

| Aspect | `singleton` (Default) | `prototype` |
| :--- | :--- | :--- |
| **Instances per Container** | Exactly **one** shared instance per `ApplicationContext`. | **New instance** created on every `getBean()` or injection request. |
| **`System.identityHashCode`** | Identical across repeated `getBean()` calls (`a == b` is `true`). | Distinct on every `getBean()` call (`a == b` is `false`). |
| **Creation Timing** | Eagerly instantiated at context startup (unless `@Lazy`). | Lazily instantiated when requested. |
| **Thread Safety** | Must be stateless or thread-safe (shared across threads). | Safe for per-request/per-task mutable state. |
| **Destruction Lifecycle** | Container invokes `@PreDestroy` on `context.close()`. | Container **does not** track or call `@PreDestroy` (caller owns cleanup). |

---

## 3. Bean Lifecycle Sequence
1. Container instantiates bean via **constructor** (resolving constructor args).
2. Dependencies are populated (already done for constructor injection).
3. `BeanPostProcessor.postProcessBeforeInitialization` runs.
4. **`@PostConstruct`** callback executes (safe for validation, cache warm-up, template setup).
5. `BeanPostProcessor.postProcessAfterInitialization` runs (AOP proxies applied if needed).
6. Bean is ready in `ApplicationContext`.
7. On `context.close()`: **`@PreDestroy`** executes on singleton beans before JVM shutdown.
