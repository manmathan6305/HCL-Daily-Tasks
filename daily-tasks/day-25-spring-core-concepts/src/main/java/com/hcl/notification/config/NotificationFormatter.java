package com.hcl.notification.config;

import java.time.Instant;

/**
 * Helper component registered explicitly via @Bean inside @Configuration
 * to contrast Java-based @Bean definitions against stereotype scanning.
 */
public class NotificationFormatter {

    private final String applicationTag;

    public NotificationFormatter(String applicationTag) {
        this.applicationTag = applicationTag;
    }

    public String format(String channel, String recipient, String message) {
        return String.format("[%s][%s][%s] To=%s | Body=%s",
                applicationTag, channel, Instant.now(), recipient, message);
    }

    public String getApplicationTag() {
        return applicationTag;
    }
}
