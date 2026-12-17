package com.hcl.notification;

import com.hcl.notification.config.NotificationLabConfig;
import com.hcl.notification.repository.NotificationAuditRepository;
import com.hcl.notification.scope.NotificationBatchContext;
import com.hcl.notification.sender.EmailNotificationSender;
import com.hcl.notification.sender.NotificationSender;
import com.hcl.notification.sender.SmsNotificationSender;
import com.hcl.notification.service.NotificationDispatcher;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationLabTest {

    @Test
    void constructorInjectionResolvesPrimaryAndQualifierCorrectly() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(NotificationLabConfig.class)) {

            NotificationDispatcher dispatcher = context.getBean(NotificationDispatcher.class);
            NotificationSender primaryBean = context.getBean(NotificationSender.class);
            NotificationSender smsBean = context.getBean("smsSender", NotificationSender.class);

            assertThat(primaryBean).isInstanceOf(EmailNotificationSender.class);
            assertThat(smsBean).isInstanceOf(SmsNotificationSender.class);
            assertThat(dispatcher.getPrimaryChannel()).isEqualTo("EMAIL");
            assertThat(dispatcher.getSmsChannel()).isEqualTo("SMS");

            String emailReceipt = dispatcher.sendDefault("user@hcl.com", "Welcome");
            String smsReceipt = dispatcher.sendSms("+91-9000011111", "OTP 1234");
            assertThat(emailReceipt).contains("[EMAIL]").contains("user@hcl.com");
            assertThat(smsReceipt).contains("[SMS]").contains("+91-9000011111");
        }
    }

    @Test
    void singletonReturnsSameIdentityHashCodeWhilePrototypeReturnsDifferentIdentityHashCodes() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(NotificationLabConfig.class)) {

            NotificationAuditRepository s1 = context.getBean(NotificationAuditRepository.class);
            NotificationAuditRepository s2 = context.getBean(NotificationAuditRepository.class);
            assertThat(s1).isSameAs(s2);
            assertThat(System.identityHashCode(s1)).isEqualTo(System.identityHashCode(s2));

            NotificationBatchContext p1 = context.getBean(NotificationBatchContext.class);
            NotificationBatchContext p2 = context.getBean(NotificationBatchContext.class);
            assertThat(p1).isNotSameAs(p2);
            assertThat(System.identityHashCode(p1)).isNotEqualTo(System.identityHashCode(p2));
            assertThat(p1.getBatchId()).isNotEqualTo(p2.getBatchId());
        }
    }
}
