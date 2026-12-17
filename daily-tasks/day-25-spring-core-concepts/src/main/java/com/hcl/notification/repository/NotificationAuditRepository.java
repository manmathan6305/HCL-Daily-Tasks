package com.hcl.notification.repository;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * In-memory audit repository demonstrating @Repository stereotype and singleton scope.
 * Every getBean() call returns the exact same instance and identityHashCode.
 */
@Repository
@Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
public class NotificationAuditRepository {

    private final List<String> auditLog = new ArrayList<>();

    public NotificationAuditRepository() {
        System.out.println("[LIFECYCLE] NotificationAuditRepository (singleton) constructor invoked (identity="
                + System.identityHashCode(this) + ")");
    }

    @PostConstruct
    public void onInit() {
        System.out.println("[LIFECYCLE] @PostConstruct NotificationAuditRepository ready");
    }

    public void record(String entry) {
        auditLog.add(entry);
    }

    public List<String> findAll() {
        return Collections.unmodifiableList(auditLog);
    }

    @PreDestroy
    public void onDestroy() {
        System.out.println("[LIFECYCLE] @PreDestroy NotificationAuditRepository flushing "
                + auditLog.size() + " audit entries");
    }
}
