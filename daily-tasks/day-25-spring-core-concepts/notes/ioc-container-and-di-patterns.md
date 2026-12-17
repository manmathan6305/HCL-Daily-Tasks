# IoC Container & Dependency Injection Patterns

## 1. Inversion of Control (IoC) & `ApplicationContext`
In traditional Java code, a service instantiates its own dependencies (`new EmailNotificationSender()`), creating tight coupling. **Inversion of Control (IoC)** delegates object creation, dependency wiring, and lifecycle management to the Spring IoC container (`ApplicationContext`).

- **`BeanFactory` vs `ApplicationContext`**: `ApplicationContext` extends `BeanFactory` with eager singleton pre-instantiation, annotation processing (`@Component`, `@Configuration`, `@PostConstruct`), internationalization, event publishing, and environment/profile resolution.
- **`AnnotationConfigApplicationContext`**: Bootstraps an annotation-driven Java SE container directly from `@Configuration` classes and `@ComponentScan` packages.

---

## 2. Constructor vs Setter vs Field Injection

| Criterion | Constructor Injection (Recommended) | Setter Injection | Field Injection (`@Autowired` on field) |
| :--- | :--- | :--- | :--- |
| **Immutability (`final` fields)** | Yes — dependencies are `final` and guaranteed non-null after construction. | No — fields must be mutable. | No — fields cannot be `final`. |
| **Required vs Optional** | Enforces mandatory dependencies at compile time. | Good only for optional/reconfigurable dependencies. | Hides dependencies; easy to construct invalid objects in tests. |
| **Unit Testing** | Pure `new MyService(mockDep)` without Spring or reflection. | Requires calling setters manually. | Requires Spring container or reflection hacks. |
| **Circular Dependencies** | Fails fast at startup (`BeanCurrentlyInCreationException`), exposing design flaws. | Masks circular dependencies until runtime. | Masks circular dependencies until runtime. |
| **Single-Constructor Rule** | Since Spring 4.3, `@Autowired` is optional on a single constructor. | Requires `@Autowired` on setter. | Requires `@Autowired` on field. |

**Rule in NotificationLab:** Constructor injection only; zero field or setter injection.

---

## 3. Resolving Multiple Bean Candidates: `@Primary` vs `@Qualifier`
When multiple beans implement `NotificationSender` (`EmailNotificationSender`, `SmsNotificationSender`), injecting `NotificationSender` without disambiguation throws `NoUniqueBeanDefinitionException`.
1. **`@Primary`**: Marks `EmailNotificationSender` as the default bean when no `@Qualifier` is specified.
2. **`@Qualifier("smsSender")`**: Explicitly selects the named bean at the constructor parameter injection point.
3. **Collection Injection (`List<NotificationSender>`)**: Injects all matching beans in order, ideal for broadcast or strategy registries.
