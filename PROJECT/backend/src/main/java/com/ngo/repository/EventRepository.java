package com.ngo.repository;

import com.ngo.model.Event;
import com.ngo.model.EventStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;

public interface EventRepository extends JpaRepository<Event, Long> {

    Page<Event> findAllByStatus(EventStatus status, Pageable pageable);

    long countByEventDateGreaterThanEqualAndStatusIn(
        LocalDateTime eventDate,
        Collection<EventStatus> statuses
    );

    long countByStatus(EventStatus status);
}
