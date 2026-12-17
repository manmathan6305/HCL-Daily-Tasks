package com.hcl.notification;

import com.hcl.notification.config.NotificationLabConfig;
import com.hcl.notification.repository.NotificationAuditRepository;
import com.hcl.notification.scope.NotificationBatchContext;
import com.hcl.notification.service.NotificationDispatcher;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * Day 25: NotificationLab Runner.
 * Bootstraps Spring Core's AnnotationConfigApplicationContext, exercises constructor DI
 * with @Primary and @Qualifier, compares singleton vs prototype identityHashCodes,
 * and closes the context cleanly to demonstrate @PreDestroy lifecycle callbacks.
 */
public class NotificationLabApplication {

    public static void main(String[] args) {
        System.out.println("=== Starting Spring Core ApplicationContext (NotificationLab) ===");

        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(NotificationLabConfig.class)) {

            NotificationDispatcher dispatcher = context.getBean(NotificationDispatcher.class);

            System.out.println("\n--- 1. Constructor DI: @Primary vs @Qualifier ---");
            System.out.println("Default (@Primary) channel : " + dispatcher.getPrimaryChannel());
            System.out.println("Explicit (@Qualifier) channel : " + dispatcher.getSmsChannel());
            dispatcher.sendDefault("alice@hcl-banking.in", "Account KYC verified successfully.");
            dispatcher.sendSms("+91-9876543210", "OTP 482910 for NEFT transfer.");
            dispatcher.broadcast("ops@hcl-banking.in", "Scheduled maintenance at 02:00 IST.");

            System.out.println("\n--- 2. Bean Scopes: Singleton vs Prototype (System.identityHashCode) ---");
            NotificationAuditRepository repo1 = context.getBean(NotificationAuditRepository.class);
            NotificationAuditRepository repo2 = context.getBean(NotificationAuditRepository.class);
            int repo1Hash = System.identityHashCode(repo1);
            int repo2Hash = System.identityHashCode(repo2);
            System.out.printf("Singleton AuditRepository #1 identityHashCode = %d%n", repo1Hash);
            System.out.printf("Singleton AuditRepository #2 identityHashCode = %d%n", repo2Hash);
            System.out.printf("Singleton same instance (repo1 == repo2)? %s%n", (repo1 == repo2));

            NotificationBatchContext batch1 = context.getBean(NotificationBatchContext.class);
            NotificationBatchContext batch2 = context.getBean(NotificationBatchContext.class);
            int batch1Hash = System.identityHashCode(batch1);
            int batch2Hash = System.identityHashCode(batch2);
            System.out.printf("Prototype BatchContext #1 (%s) identityHashCode = %d%n", batch1.getBatchId(), batch1Hash);
            System.out.printf("Prototype BatchContext #2 (%s) identityHashCode = %d%n", batch2.getBatchId(), batch2Hash);
            System.out.printf("Prototype same instance (batch1 == batch2)? %s%n", (batch1 == batch2));

            System.out.println("\nTotal audit entries recorded in singleton repo: " + repo1.findAll().size());
            System.out.println("\n--- 3. Closing ApplicationContext (@PreDestroy triggers for singletons) ---");
        }

        System.out.println("=== ApplicationContext Closed ===");
    }
}
