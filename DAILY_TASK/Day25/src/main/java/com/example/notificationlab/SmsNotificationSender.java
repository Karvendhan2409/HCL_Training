package com.example.notificationlab;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

/**
 * SMS channel implementation of {@link NotificationSender}, selected via {@code @Qualifier("smsSender")}.
 */
@Component("smsSender")
public class SmsNotificationSender implements NotificationSender {
    private final LifecycleTracker lifecycleTracker;

    public SmsNotificationSender(LifecycleTracker lifecycleTracker) {
        this.lifecycleTracker = lifecycleTracker;
        lifecycleTracker.record("smsSender", "CONSTRUCTOR", this);
    }

    @PostConstruct
    public void onPostConstruct() {
        lifecycleTracker.record("smsSender", "@PostConstruct", this);
    }

    @PreDestroy
    public void onPreDestroy() {
        lifecycleTracker.record("smsSender", "@PreDestroy", this);
    }

    @Override
    public String channel() {
        return "SMS";
    }

    @Override
    public String send(String recipient, String message) {
        return "[SMS] To=%s | Body=%s".formatted(recipient, message);
    }
}
