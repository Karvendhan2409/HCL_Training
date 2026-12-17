package com.example.notificationlab;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * Dispatches notifications using constructor injection, demonstrating both
 * {@code @Primary} default resolution and explicit {@code @Qualifier} selection.
 */
@Service
public class NotificationDispatcher {
    private final NotificationSender primarySender;
    private final NotificationSender emailSender;
    private final NotificationSender smsSender;
    private final LifecycleTracker lifecycleTracker;

    public NotificationDispatcher(
            NotificationSender primarySender,
            @Qualifier("emailSender") NotificationSender emailSender,
            @Qualifier("smsSender") NotificationSender smsSender,
            LifecycleTracker lifecycleTracker) {
        this.primarySender = primarySender;
        this.emailSender = emailSender;
        this.smsSender = smsSender;
        this.lifecycleTracker = lifecycleTracker;
        lifecycleTracker.record("notificationDispatcher", "CONSTRUCTOR", this);
    }

    @PostConstruct
    public void onPostConstruct() {
        lifecycleTracker.record("notificationDispatcher", "@PostConstruct", this);
    }

    @PreDestroy
    public void onPreDestroy() {
        lifecycleTracker.record("notificationDispatcher", "@PreDestroy", this);
    }

    public String sendViaPrimary(String recipient, String message) {
        return primarySender.send(recipient, message);
    }

    public String sendViaEmail(String recipient, String message) {
        return emailSender.send(recipient, message);
    }

    public String sendViaSms(String recipient, String message) {
        return smsSender.send(recipient, message);
    }

    public NotificationSender primarySender() {
        return primarySender;
    }

    public NotificationSender emailSender() {
        return emailSender;
    }

    public NotificationSender smsSender() {
        return smsSender;
    }
}
