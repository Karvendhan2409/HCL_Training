package com.ngo.service;

import com.ngo.dto.response.EventRegistrationResponse;
import com.ngo.dto.response.EventResponse;
import com.ngo.model.Event;
import com.ngo.model.EventRegistration;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {

    public EventResponse toResponse(Event event) {
        return new EventResponse(
            event.getId(),
            event.getTitle(),
            event.getDescription(),
            event.getLocation(),
            event.getEventDate(),
            event.getCapacity(),
            event.getStatus(),
            event.getCoordinator().getId(),
            event.getCoordinator().getName()
        );
    }

    public EventRegistrationResponse toResponse(EventRegistration registration) {
        return new EventRegistrationResponse(
            registration.getId(),
            registration.getEvent().getId(),
            registration.getEvent().getTitle(),
            registration.getVolunteerProfile().getId(),
            registration.getVolunteerProfile().getUser().getName(),
            registration.getRegistrationStatus(),
            registration.getAttendance(),
            registration.getRegisteredAt(),
            registration.getReviewedAt(),
            registration.getReviewedBy() == null
                ? null
                : registration.getReviewedBy().getName()
        );
    }
}
