package com.ngo.repository;

import com.ngo.model.Event;
import com.ngo.model.EventStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {

    @Override
    @EntityGraph(attributePaths = "coordinator")
    Optional<Event> findById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select event from Event event where event.id = :id")
    Optional<Event> findByIdForUpdate(@Param("id") Long id);

    @Override
    @EntityGraph(attributePaths = "coordinator")
    Page<Event> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "coordinator")
    Page<Event> findAllByStatus(EventStatus status, Pageable pageable);

    long countByEventDateGreaterThanEqualAndStatusIn(
        LocalDateTime eventDate,
        Collection<EventStatus> statuses
    );

    long countByStatus(EventStatus status);
}
