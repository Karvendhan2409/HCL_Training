package com.example.notificationlab;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * Primary Email channel implementation of {@link NotificationSender}.
 */
@Component("emailSender")
@Primary
public class EmailNotificationSender implements NotificationSender {
    private final LifecycleTracker lifecycleTracker;

    public EmailNotificationSender(LifecycleTracker lifecycleTracker) {
        this.lifecycleTracker = lifecycleTracker;
        lifecycleTracker.record("emailSender", "CONSTRUCTOR", this);
    }

    @PostConstruct
    public void onPostConstruct() {
        lifecycleTracker.record("emailSender", "@PostConstruct", this);
    }

    @PreDestroy
    public void onPreDestroy() {
        lifecycleTracker.record("emailSender", "@PreDestroy", this);
    }

    @Override
    public String channel() {
        return "EMAIL";
    }

    @Override
    public String send(String recipient, String message) {
        return "[EMAIL] To=%s | Body=%s".formatted(recipient, message);
    }
}
