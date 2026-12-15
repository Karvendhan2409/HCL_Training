package com.ngo.repository;

import com.ngo.model.EventRegistration;
import com.ngo.model.RegistrationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.Optional;

public interface EventRegistrationRepository extends JpaRepository<EventRegistration, Long> {

    boolean existsByEventIdAndVolunteerProfileId(Long eventId, Long volunteerProfileId);

    long countByEventIdAndRegistrationStatusIn(
        Long eventId,
        Collection<RegistrationStatus> statuses
    );

    @Override
    @EntityGraph(attributePaths = {
        "event",
        "volunteerProfile",
        "volunteerProfile.user",
        "reviewedBy"
    })
    Optional<EventRegistration> findById(Long id);

    @EntityGraph(attributePaths = {
        "event",
        "volunteerProfile",
        "volunteerProfile.user",
        "reviewedBy"
    })
    Page<EventRegistration> findAllByEventId(Long eventId, Pageable pageable);

    @EntityGraph(attributePaths = {
        "event",
        "volunteerProfile",
        "volunteerProfile.user",
        "reviewedBy"
    })
    Page<EventRegistration> findAllByVolunteerProfileUserEmail(
        String email,
        Pageable pageable
    );
}
