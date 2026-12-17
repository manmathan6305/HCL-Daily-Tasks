# Spring Boot Auto-Configuration & Starters

## 1. Spring Initializr & Starters
Spring Boot starters (`spring-boot-starter-web`, `spring-boot-starter-actuator`, `spring-boot-starter-test`) bundle curated, version-compatible dependency graphs managed by `spring-boot-starter-parent`.
- **`spring-boot-starter-web`**: Pulls in Spring MVC, embedded Tomcat, Jackson JSON, and Bean Validation hooks.
- **`spring-boot-starter-actuator`**: Exposes production-ready operational endpoints (`/actuator/health`, `/actuator/info`, `/actuator/env`, `/actuator/beans`).
- **`spring-boot-devtools`** (optional in local IDE workflows): Provides fast restart on classpath changes and LiveReload, automatically disabled when running a packaged executable JAR.

---

## 2. How Auto-Configuration Works (`@SpringBootApplication`)
`@SpringBootApplication` combines three annotations:
1. `@SpringBootConfiguration` (marks the main `@Configuration` class).
2. `@ComponentScan` (scans `com.hcl.banking` and subpackages).
3. `@EnableAutoConfiguration` (loads candidate auto-configuration classes from `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`).

### Conditional Beans (`@ConditionalOn*`)
Auto-configuration classes only register beans when conditions match:
- `@ConditionalOnClass` — e.g., `DispatcherServlet` on the classpath activates `WebMvcAutoConfiguration`.
- `@ConditionalOnMissingBean` — backs off automatically if you define your own custom bean (e.g., custom `ObjectMapper`).
- `@ConditionalOnProperty` — used in `ConditionalBannerConfig` (`banking.service.audit-log-enabled=true`) to toggle startup audit logging by profile.

---

## 3. Viewing the Condition Evaluation Report (`--debug`)
Running the application with `--debug` prints the **CONDITIONS EVALUATION REPORT**, divided into:
- **Positive matches**: Auto-configurations that activated (e.g., `DispatcherServletAutoConfiguration`, `WebMvcAutoConfiguration`, `JacksonAutoConfiguration`, `EndpointAutoConfiguration`).
- **Negative matches**: Auto-configurations skipped because required classes/properties were absent (e.g., `DataSourceAutoConfiguration` skipped since no JDBC driver is added yet).
- **Exclusions / Unconditional classes**.

---

## 4. Layered Package Structure
```text
com.hcl.banking
├── BankingServiceApplication.java
├── config/          # @ConfigurationProperties & conditional @Configuration beans
├── controller/      # @RestController HTTP endpoints
├── service/         # @Service domain orchestration
├── repository/      # @Repository data access
├── model/           # Domain entities / records
└── dto/             # Request & response DTO records
```
`@SpringBootApplication` sits in the root package `com.hcl.banking` so `@ComponentScan` discovers every subpackage automatically.
