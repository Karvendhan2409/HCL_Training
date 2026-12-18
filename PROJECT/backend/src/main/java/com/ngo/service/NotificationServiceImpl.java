package com.ngo.service;

import com.ngo.dto.response.NotificationResponse;
import com.ngo.dto.response.PageResponse;
import com.ngo.exception.ResourceNotFoundException;
import com.ngo.model.Notification;
import com.ngo.model.NotificationType;
import com.ngo.model.User;
import com.ngo.repository.NotificationRepository;
import com.ngo.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationServiceImpl(
        NotificationRepository notificationRepository,
        UserRepository userRepository
    ) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> getMyNotifications(
        Authentication authentication,
        int page,
        int size
    ) {
        User recipient = findUser(authentication);
        return PageResponse.from(notificationRepository
            .findAllByRecipientIdOrderByCreatedAtDesc(
                recipient.getId(),
                PageRequest.of(page, size)
            )
            .map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(Authentication authentication) {
        User recipient = findUser(authentication);
        return notificationRepository.countByRecipientIdAndReadAtIsNull(
            recipient.getId()
        );
    }

    @Override
    @Transactional
    public void markRead(Long id, Authentication authentication) {
        User recipient = findUser(authentication);
        Notification notification = notificationRepository
            .findByIdAndRecipientId(id, recipient.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        notification.markRead();
    }

    @Override
    @Transactional
    public void markAllRead(Authentication authentication) {
        User recipient = findUser(authentication);
        notificationRepository
            .findAllByRecipientIdOrderByCreatedAtDesc(
                recipient.getId(),
                PageRequest.of(0, 1000, Sort.by(Sort.Direction.DESC, "createdAt"))
            )
            .forEach(Notification::markRead);
    }

    @Override
    @Transactional
    public void create(
        User recipient,
        String title,
        String message,
        NotificationType type
    ) {
        notificationRepository.save(new Notification(recipient, title, message, type));
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
            notification.getId(),
            notification.getTitle(),
            notification.getMessage(),
            notification.getType(),
            notification.getCreatedAt(),
            notification.getReadAt()
        );
    }

    private User findUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
            .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
    }
}
