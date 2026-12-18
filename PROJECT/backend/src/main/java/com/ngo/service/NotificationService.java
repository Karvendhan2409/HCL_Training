package com.ngo.service;

import com.ngo.dto.response.NotificationResponse;
import com.ngo.dto.response.PageResponse;
import com.ngo.model.NotificationType;
import com.ngo.model.User;
import org.springframework.security.core.Authentication;

public interface NotificationService {

    PageResponse<NotificationResponse> getMyNotifications(
        Authentication authentication,
        int page,
        int size
    );

    long getUnreadCount(Authentication authentication);

    void markRead(Long id, Authentication authentication);

    void markAllRead(Authentication authentication);

    void create(
        User recipient,
        String title,
        String message,
        NotificationType type
    );
}
