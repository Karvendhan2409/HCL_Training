package com.hcl.training.assignment10.service;

public final class NotificationDeliveryException extends RuntimeException {
    public NotificationDeliveryException(Throwable cause) {
        super("Notification delivery failed", cause);
    }
}
