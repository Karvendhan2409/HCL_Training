package com.ngo.dto.response;

import com.ngo.model.NotificationType;

import java.time.LocalDateTime;

public record NotificationResponse(
    Long id,
    String title,
    String message,
    NotificationType type,
    LocalDateTime createdAt,
    LocalDateTime readAt
) {
}
