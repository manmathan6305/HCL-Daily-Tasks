# 📅 Day 25: Spring Core Concepts (`NotificationLab`)

## 📋 Task Overview
- **Topic:** `Spring Core Concepts`
- **Module / Sprint:** Week 5, Sprint 3 · Module 6
- **Daily Hands-on Task:** Notification Lab: interface `NotificationSender` with Email and SMS implementations; inject via constructor, choose with `@Qualifier` and `@Primary`; log bean lifecycle; show singleton vs prototype with identity hash codes.
- **Project Task:** Plan your services: list the beans (services, repositories, strategies) your project will need and how they are injected.
- **Deliverables:** `NotificationLab project` ([pom.xml](./pom.xml), `src/`, and [project-beans-plan.md](./deliverables/project-beans-plan.md))
- **Git Commit:** `day-25: spring-core-concepts`
- **Done When Criteria:** `Constructor injection only; scopes demonstrated`

---

## 🏗️ Architecture & Project Structure
```text
day-25-spring-core-concepts/
├── deliverables/
│   └── project-beans-plan.md                      # Smart Banking bean inventory & constructor DI graph
├── notes/
│   ├── bean-scopes-lifecycle-and-config.md        # Singleton vs prototype, @PostConstruct/@PreDestroy, @Bean vs stereotypes
│   └── ioc-container-and-di-patterns.md           # ApplicationContext, constructor vs setter vs field DI
├── src/
│   ├── main/java/com/hcl/notification/
│   │   ├── config/
│   │   │   ├── NotificationFormatter.java         # @Bean helper class
│   │   │   └── NotificationLabConfig.java         # @Configuration + @ComponentScan + @Bean
│   │   ├── repository/
│   │   │   └── NotificationAuditRepository.java   # @Repository (singleton scope)
│   │   ├── scope/
│   │   │   └── NotificationBatchContext.java      # @Component @Scope("prototype")
│   │   ├── sender/
│   │   │   ├── EmailNotificationSender.java       # @Component("emailSender") @Primary
│   │   │   ├── NotificationSender.java            # Strategy interface
│   │   │   └── SmsNotificationSender.java         # @Component("smsSender")
│   │   ├── service/
│   │   │   └── NotificationDispatcher.java        # @Service (strict constructor injection only)
│   │   └── NotificationLabApplication.java        # AnnotationConfigApplicationContext runner
│   └── test/java/com/hcl/notification/
│       └── NotificationLabTest.java               # JUnit 5 verification tests
├── pom.xml
└── README.md
```

---

## ⚙️ Build, Run & Test
```bash
# Run unit tests (verifies @Primary, @Qualifier, singleton vs prototype identityHashCode)
mvn test

# Run NotificationLabApplication to observe lifecycle logs and scope hash codes
mvn compile exec:java -Dexec.mainClass="com.hcl.notification.NotificationLabApplication"
```
