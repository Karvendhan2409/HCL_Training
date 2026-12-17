package com.example.notificationlab;

/**
 * Contract for delivering notifications across a concrete channel.
 */
public interface NotificationSender {
    String channel();

    String send(String recipient, String message);
}
