package com.ngo.repository;

import com.ngo.model.EventRegistration;
import com.ngo.model.RegistrationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;

public interface EventRegistrationRepository extends JpaRepository<EventRegistration, Long> {

    @Query("""
        select case when count(registration) > 0 then true else false end
        from EventRegistration registration
        where registration.event.id = :eventId
          and registration.volunteerProfile.id = :volunteerProfileId
        """)
    boolean existsByEventIdAndVolunteerProfileId(
        @Param("eventId") Long eventId,
        @Param("volunteerProfileId") Long volunteerProfileId
    );

    @Query("""
        select count(registration) from EventRegistration registration
        where registration.event.id = :eventId
          and registration.registrationStatus in :statuses
        """)
    long countByEventIdAndRegistrationStatusIn(
        @Param("eventId") Long eventId,
        @Param("statuses") Collection<RegistrationStatus> statuses
    );

    @Query("select registration from EventRegistration registration where registration.event.id = :eventId")
    Page<EventRegistration> findAllByEventId(
        @Param("eventId") Long eventId,
        Pageable pageable
    );

    @Query("""
        select registration from EventRegistration registration
        where registration.volunteerProfile.id = :volunteerProfileId
        """)
    Page<EventRegistration> findAllByVolunteerProfileId(
        @Param("volunteerProfileId") Long volunteerProfileId,
        Pageable pageable
    );
}
