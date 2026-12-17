package com.hcl.notification.service;

import com.hcl.notification.repository.NotificationAuditRepository;
import com.hcl.notification.sender.NotificationSender;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Orchestrating service using STRICT constructor injection only.
 * Demonstrates @Primary resolution (defaultSender) vs @Qualifier("smsSender"),
 * plus collection injection of all NotificationSender strategies.
 */
@Service
public class NotificationDispatcher {

    private final NotificationSender primarySender;
    private final NotificationSender smsSender;
    private final NotificationAuditRepository auditRepository;
    private final List<NotificationSender> allSenders;

    public NotificationDispatcher(
            NotificationSender primarySender,
            @Qualifier("smsSender") NotificationSender smsSender,
            NotificationAuditRepository auditRepository,
            List<NotificationSender> allSenders) {
        this.primarySender = primarySender;
        this.smsSender = smsSender;
        this.auditRepository = auditRepository;
        this.allSenders = List.copyOf(allSenders);
        System.out.println("[LIFECYCLE] NotificationDispatcher constructor injected primary="
                + primarySender.channel() + ", qualified=" + smsSender.channel()
                + ", totalStrategies=" + this.allSenders.size());
    }

    @PostConstruct
    public void onInit() {
        System.out.println("[LIFECYCLE] @PostConstruct NotificationDispatcher ready for dispatch");
    }

    public String sendDefault(String recipient, String message) {
        String receipt = primarySender.send(recipient, message);
        auditRepository.record(receipt);
        return receipt;
    }

    public String sendSms(String phoneNumber, String message) {
        String receipt = smsSender.send(phoneNumber, message);
        auditRepository.record(receipt);
        return receipt;
    }

    public List<String> broadcast(String recipient, String message) {
        return allSenders.stream()
                .map(sender -> {
                    String receipt = sender.send(recipient, message);
                    auditRepository.record(receipt);
                    return receipt;
                })
                .toList();
    }

    public String getPrimaryChannel() {
        return primarySender.channel();
    }

    public String getSmsChannel() {
        return smsSender.channel();
    }

    @PreDestroy
    public void onDestroy() {
        System.out.println("[LIFECYCLE] @PreDestroy NotificationDispatcher shutting down");
    }
}
