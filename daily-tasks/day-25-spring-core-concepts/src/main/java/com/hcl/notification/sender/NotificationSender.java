package com.hcl.notification.sender;

/**
 * Strategy interface for sending notifications across delivery channels.
 */
public interface NotificationSender {

    /**
     * @return the channel identifier (e.g., EMAIL, SMS)
     */
    String channel();

    /**
     * Delivers a formatted notification to the specified recipient.
     *
     * @param recipient target address or phone number
     * @param message   notification payload
     * @return structured delivery receipt
     */
    String send(String recipient, String message);
}
