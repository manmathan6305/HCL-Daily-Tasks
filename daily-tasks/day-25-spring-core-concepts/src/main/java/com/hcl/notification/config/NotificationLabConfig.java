package com.hcl.notification.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Central Spring Java Configuration class for NotificationLab.
 * Demonstrates @Configuration + @ComponentScan alongside explicit @Bean registration.
 */
@Configuration
@ComponentScan(basePackages = "com.hcl.notification")
public class NotificationLabConfig {

    @Bean
    public NotificationFormatter notificationFormatter() {
        System.out.println("[LIFECYCLE] @Bean NotificationLabConfig#notificationFormatter() creating bean");
        return new NotificationFormatter("HCL-NOTIFY-LAB");
    }
}
