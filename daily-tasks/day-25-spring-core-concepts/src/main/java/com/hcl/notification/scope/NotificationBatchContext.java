package com.hcl.notification.scope;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Prototype-scoped bean representing a per-request notification batch context.
 * Spring creates a fresh instance (with a new identityHashCode) on every getBean() lookup,
 * and does NOT manage @PreDestroy for prototype beans.
 */
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class NotificationBatchContext {

    private final String batchId;

    public NotificationBatchContext() {
        this.batchId = "BATCH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        System.out.println("[LIFECYCLE] NotificationBatchContext (prototype) constructor invoked (batchId="
                + batchId + ", identity=" + System.identityHashCode(this) + ")");
    }

    @PostConstruct
    public void onInit() {
        System.out.println("[LIFECYCLE] @PostConstruct NotificationBatchContext initialized batchId=" + batchId);
    }

    public String getBatchId() {
        return batchId;
    }

    @PreDestroy
    public void onDestroy() {
        // Spring container intentionally does NOT invoke @PreDestroy on prototype-scoped beans.
        System.out.println("[LIFECYCLE] @PreDestroy NotificationBatchContext (manual cleanup only) batchId=" + batchId);
    }
}
