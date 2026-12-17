package com.hcl.notification.sender;

import com.hcl.notification.config.NotificationFormatter;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

/**
 * Secondary NotificationSender implementation delivering messages via SMS.
 * Selected explicitly using @Qualifier("smsSender").
 */
@Component("smsSender")
public class SmsNotificationSender implements NotificationSender {

    private final NotificationFormatter formatter;

    public SmsNotificationSender(NotificationFormatter formatter) {
        this.formatter = formatter;
        System.out.println("[LIFECYCLE] SmsNotificationSender constructor invoked (identity="
                + System.identityHashCode(this) + ")");
    }

    @PostConstruct
    public void onInit() {
        System.out.println("[LIFECYCLE] @PostConstruct SmsNotificationSender initialized gateway client");
    }

    @Override
    public String channel() {
        return "SMS";
    }

    @Override
    public String send(String recipient, String message) {
        String formatted = formatter.format(channel(), recipient, message);
        System.out.println("[SMS-DISPATCH]   " + formatted);
        return formatted;
    }

    @PreDestroy
    public void onDestroy() {
        System.out.println("[LIFECYCLE] @PreDestroy SmsNotificationSender closing SMS gateway session");
    }
}
