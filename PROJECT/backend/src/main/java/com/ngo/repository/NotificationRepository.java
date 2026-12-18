package com.ngo.repository;

import com.ngo.model.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Query("""
        select notification from Notification notification
        where notification.recipient.id = :recipientId
        order by notification.createdAt desc
        """)
    Page<Notification> findAllByRecipientIdOrderByCreatedAtDesc(
        @Param("recipientId") Long recipientId,
        Pageable pageable
    );

    @Query("""
        select count(notification) from Notification notification
        where notification.recipient.id = :recipientId and notification.readAt is null
        """)
    long countByRecipientIdAndReadAtIsNull(@Param("recipientId") Long recipientId);

    @Query("""
        select notification from Notification notification
        where notification.id = :id and notification.recipient.id = :recipientId
        """)
    Optional<Notification> findByIdAndRecipientId(
        @Param("id") Long id,
        @Param("recipientId") Long recipientId
    );
}
