# Day 25: NotificationLab Verified Execution Output

Executed with:
```bash
mvn -o package
java -jar target/notification-lab-1.0.0.jar
```

## Observed Console Output
```text
=== Starting Spring Core ApplicationContext (NotificationLab) ===
[LIFECYCLE] NotificationAuditRepository (singleton) constructor invoked (identity=2097905212)
[LIFECYCLE] @PostConstruct NotificationAuditRepository ready
[LIFECYCLE] @Bean NotificationLabConfig#notificationFormatter() creating bean
[LIFECYCLE] EmailNotificationSender constructor invoked (identity=212890971)
[LIFECYCLE] @PostConstruct EmailNotificationSender initialized SMTP template with tag=HCL-NOTIFY-LAB
[LIFECYCLE] SmsNotificationSender constructor invoked (identity=856055143)
[LIFECYCLE] @PostConstruct SmsNotificationSender initialized gateway client
[LIFECYCLE] NotificationDispatcher constructor injected primary=EMAIL, qualified=SMS, totalStrategies=2
[LIFECYCLE] @PostConstruct NotificationDispatcher ready for dispatch

--- 1. Constructor DI: @Primary vs @Qualifier ---
Default (@Primary) channel : EMAIL
Explicit (@Qualifier) channel : SMS
[EMAIL-DISPATCH] [HCL-NOTIFY-LAB][EMAIL][2026-12-17T10:39:29.577454100Z] To=alice@hcl-banking.in | Body=Account KYC verified successfully.
[SMS-DISPATCH]   [HCL-NOTIFY-LAB][SMS][2026-12-17T10:39:29.581151300Z] To=+91-9876543210 | Body=OTP 482910 for NEFT transfer.
[EMAIL-DISPATCH] [HCL-NOTIFY-LAB][EMAIL][2026-12-17T10:39:29.582272Z] To=ops@hcl-banking.in | Body=Scheduled maintenance at 02:00 IST.
[SMS-DISPATCH]   [HCL-NOTIFY-LAB][SMS][2026-12-17T10:39:29.582825400Z] To=ops@hcl-banking.in | Body=Scheduled maintenance at 02:00 IST.

--- 2. Bean Scopes: Singleton vs Prototype (System.identityHashCode) ---
Singleton AuditRepository #1 identityHashCode = 2097905212
Singleton AuditRepository #2 identityHashCode = 2097905212
Singleton same instance (repo1 == repo2)? true
[LIFECYCLE] NotificationBatchContext (prototype) constructor invoked (batchId=BATCH-C0D5F6B0, identity=1371376476)
[LIFECYCLE] @PostConstruct NotificationBatchContext initialized batchId=BATCH-C0D5F6B0
[LIFECYCLE] NotificationBatchContext (prototype) constructor invoked (batchId=BATCH-27ED60B7, identity=2068897588)
[LIFECYCLE] @PostConstruct NotificationBatchContext initialized batchId=BATCH-27ED60B7
Prototype BatchContext #1 (BATCH-C0D5F6B0) identityHashCode = 1371376476
Prototype BatchContext #2 (BATCH-27ED60B7) identityHashCode = 2068897588
Prototype same instance (batch1 == batch2)? false

Total audit entries recorded in singleton repo: 4

--- 3. Closing ApplicationContext (@PreDestroy triggers for singletons) ---
[LIFECYCLE] @PreDestroy NotificationDispatcher shutting down
[LIFECYCLE] @PreDestroy SmsNotificationSender closing SMS gateway session
[LIFECYCLE] @PreDestroy EmailNotificationSender releasing SMTP connection pool
[LIFECYCLE] @PreDestroy NotificationAuditRepository flushing 4 audit entries
=== ApplicationContext Closed ===
```

## JUnit 5 Verification (`mvn -o test`)
- `NotificationLabTest`: `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0`
