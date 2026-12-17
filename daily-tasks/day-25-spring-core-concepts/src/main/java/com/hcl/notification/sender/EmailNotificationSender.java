package com.hcl.notification.sender;

import com.hcl.notification.config.NotificationFormatter;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * Primary NotificationSender implementation delivering messages via Email.
 * Marked @Primary so unqualified constructor injection defaults to Email.
 */
@Component("emailSender")
@Primary
public class EmailNotificationSender implements NotificationSender {

    private final NotificationFormatter formatter;

    public EmailNotificationSender(NotificationFormatter formatter) {
        this.formatter = formatter;
        System.out.println("[LIFECYCLE] EmailNotificationSender constructor invoked (identity="
                + System.identityHashCode(this) + ")");
    }

    @PostConstruct
    public void onInit() {
        System.out.println("[LIFECYCLE] @PostConstruct EmailNotificationSender initialized SMTP template with tag="
                + formatter.getApplicationTag());
    }

    @Override
    public String channel() {
        return "EMAIL";
    }

    @Override
    public String send(String recipient, String message) {
        String formatted = formatter.format(channel(), recipient, message);
        System.out.println("[EMAIL-DISPATCH] " + formatted);
        return formatted;
    }

    @PreDestroy
    public void onDestroy() {
        System.out.println("[LIFECYCLE] @PreDestroy EmailNotificationSender releasing SMTP connection pool");
    }
}
