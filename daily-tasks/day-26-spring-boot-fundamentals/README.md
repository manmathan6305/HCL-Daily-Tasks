# 📅 Day 26: Spring Boot Fundamentals (`banking-service`)

## 📋 Task Overview
- **Topic:** `Spring Boot Fundamentals`
- **Module / Sprint:** Week 5, Sprint 3 · Module 6
- **Daily Hands-on Task:** Create a Spring Boot app with web + actuator starters; externalise 3 settings with `@ConfigurationProperties`; switch values with `dev` and `prod` profiles; view auto-configuration report (`--debug`).
- **Project Task:** Generate your first domain service (`banking-service`) with layered packages and profile-based configuration.
- **Deliverables:** `Service skeleton pushed` (`banking-service` Maven project + `deliverables/`)
- **Git Commit:** `day-26: spring-boot-fundamentals`
- **Done When Criteria:** `App starts in dev and prod profiles`

---

## 🏗️ Architecture & Project Structure
```text
day-26-spring-boot-fundamentals/
├── deliverables/
│   ├── auto-config-debug-report.md                # Captured --debug Conditions Evaluation Report
│   └── profile-verification-log.md                # Captured dev & prod startup + Actuator output
├── notes/
│   ├── profiles-and-configuration-properties.md   # dev/test/prod YAML & @ConfigurationProperties
│   └── spring-boot-auto-configuration-and-starters.md # Starters, @ConditionalOn*, layered structure
├── src/
│   ├── main/
│   │   ├── java/com/hcl/banking/
│   │   │   ├── config/
│   │   │   │   ├── BankingServiceProperties.java  # @ConfigurationProperties record (5 settings)
│   │   │   │   └── ConditionalBannerConfig.java   # @ConditionalOnProperty startup logger
│   │   │   ├── controller/
│   │   │   │   └── SystemConfigController.java    # GET /api/v1/system/config & /branches
│   │   │   ├── dto/
│   │   │   │   └── SystemConfigResponse.java
│   │   │   ├── model/
│   │   │   │   └── BranchInfo.java
│   │   │   ├── repository/
│   │   │   │   └── InMemoryBranchRepository.java
│   │   │   ├── service/
│   │   │   │   └── BankingSystemService.java
│   │   │   └── BankingServiceApplication.java
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       ├── application-test.yml
│   │       └── application-prod.yml
│   └── test/java/com/hcl/banking/
│       ├── DevProfileSmokeTest.java
│       └── ProdProfileSmokeTest.java
├── pom.xml
└── README.md
```

---

## ⚙️ Build, Run & Verification
```bash
# Run profile smoke tests (dev + prod)
mvn test

# Start in dev profile (port 8081)
mvn spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=dev"

# Start in prod profile (port 8082) with auto-configuration debug report
mvn spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=prod --debug"
```
