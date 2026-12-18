package com.ngo.service;

import com.ngo.dto.request.AttendanceUpdateRequest;
import com.ngo.dto.request.EventRegistrationStatusUpdateRequest;
import com.ngo.dto.request.EventRequest;
import com.ngo.dto.request.EventStatusUpdateRequest;
import com.ngo.dto.request.EventUpdateRequest;
import com.ngo.dto.response.EventRegistrationResponse;
import com.ngo.dto.response.EventResponse;
import com.ngo.dto.response.PageResponse;
import com.ngo.exception.BusinessRuleException;
import com.ngo.exception.DuplicateResourceException;
import com.ngo.exception.ResourceNotFoundException;
import com.ngo.model.AttendanceStatus;
import com.ngo.model.Event;
import com.ngo.model.EventRegistration;
import com.ngo.model.EventStatus;
import com.ngo.model.RegistrationStatus;
import com.ngo.model.User;
import com.ngo.model.UserRole;
import com.ngo.model.VolunteerApplicationStatus;
import com.ngo.model.VolunteerProfile;
import com.ngo.repository.EventRegistrationRepository;
import com.ngo.repository.EventRepository;
import com.ngo.repository.UserRepository;
import com.ngo.repository.VolunteerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventServiceImpl implements EventService {

    private static final List<RegistrationStatus> ACTIVE_REGISTRATION_STATUSES =
        List.of(RegistrationStatus.PENDING, RegistrationStatus.APPROVED);

    private final EventRepository eventRepository;
    private final EventRegistrationRepository registrationRepository;
    private final UserRepository userRepository;
    private final VolunteerRepository volunteerRepository;
    private final EventMapper eventMapper;

    public EventServiceImpl(
        EventRepository eventRepository,
        EventRegistrationRepository registrationRepository,
        UserRepository userRepository,
        VolunteerRepository volunteerRepository,
        EventMapper eventMapper
    ) {
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.userRepository = userRepository;
        this.volunteerRepository = volunteerRepository;
        this.eventMapper = eventMapper;
    }

    @Override
    @Transactional
    public EventResponse create(EventRequest request, Authentication authentication) {
        User coordinator = findCurrentUser(authentication);
        assertManagerRole(coordinator);

        Event event = new Event(
            request.title().trim(),
            normalizeNullable(request.description()),
            request.location().trim(),
            request.eventDate(),
            request.capacity(),
            EventStatus.DRAFT,
            coordinator
        );
        return eventMapper.toResponse(eventRepository.save(event));
    }

    @Override
    @Transactional(readOnly = true)
    public EventResponse getById(Long id) {
        return eventMapper.toResponse(findEvent(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<EventResponse> getAll(EventStatus status, Pageable pageable) {
        Page<EventResponse> events = status == null
            ? eventRepository.findAll(pageable).map(eventMapper::toResponse)
            : eventRepository.findAllByStatus(status, pageable)
                .map(eventMapper::toResponse);
        return PageResponse.from(events);
    }

    @Override
    @Transactional
    public EventResponse update(
        Long id,
        EventUpdateRequest request,
        Authentication authentication
    ) {
        Event event = findEvent(id);
        User currentUser = findCurrentUser(authentication);
        assertCanManage(event, currentUser);
        assertEditable(event);

        long activeRegistrations = countActiveRegistrations(id);
        if (request.capacity() < activeRegistrations) {
            throw new BusinessRuleException(
                "Capacity cannot be lower than active registration count"
            );
        }

        event.setTitle(request.title().trim());
        event.setDescription(normalizeNullable(request.description()));
        event.setLocation(request.location().trim());
        event.setEventDate(request.eventDate());
        event.setCapacity(request.capacity());
        return eventMapper.toResponse(event);
    }

    @Override
    @Transactional
    public EventResponse updateStatus(
        Long id,
        EventStatusUpdateRequest request,
        Authentication authentication
    ) {
        Event event = findEvent(id);
        User currentUser = findCurrentUser(authentication);
        assertCanManage(event, currentUser);

        long activeRegistrations = countActiveRegistrations(id);
        validateStatusTransition(event, request.status(), activeRegistrations);
        event.setStatus(request.status());
        return eventMapper.toResponse(event);
    }

    @Override
    @Transactional
    public void cancel(Long id, Authentication authentication) {
        Event event = findEvent(id);
        User currentUser = findCurrentUser(authentication);
        assertCanManage(event, currentUser);
        if (event.getStatus() == EventStatus.COMPLETED
            || event.getStatus() == EventStatus.CANCELLED) {
            throw new BusinessRuleException("This event is already closed");
        }
        event.setStatus(EventStatus.CANCELLED);
    }

    @Override
    @Transactional
    public EventRegistrationResponse register(
        Long eventId,
        Authentication authentication
    ) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        if (event.getStatus() != EventStatus.OPEN) {
            throw new BusinessRuleException("Event is not open for registration");
        }

        User volunteerUser = findCurrentUser(authentication);
        VolunteerProfile volunteer = volunteerRepository.findByUserId(volunteerUser.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Volunteer profile not found"));
        if (volunteer.getApprovalStatus() != VolunteerApplicationStatus.APPROVED) {
            throw new BusinessRuleException("Volunteer application is not approved");
        }
        if (registrationRepository.existsByEventIdAndVolunteerProfileId(
            eventId,
            volunteer.getId()
        )) {
            throw new DuplicateResourceException(
                "Volunteer is already registered for this event"
            );
        }

        long activeRegistrations = countActiveRegistrations(eventId);
        if (activeRegistrations >= event.getCapacity()) {
            event.setStatus(EventStatus.FULL);
            throw new BusinessRuleException("Event capacity is full");
        }

        EventRegistration registration = new EventRegistration(
            event,
            volunteer,
            RegistrationStatus.PENDING,
            AttendanceStatus.NOT_RECORDED,
            LocalDateTime.now()
        );
        EventRegistration saved = registrationRepository.save(registration);
        if (activeRegistrations + 1 >= event.getCapacity()) {
            event.setStatus(EventStatus.FULL);
        }
        return eventMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<EventRegistrationResponse> getRegistrations(
        Long eventId,
        Pageable pageable,
        Authentication authentication
    ) {
        Event event = findEvent(eventId);
        assertCanManage(event, findCurrentUser(authentication));
        Page<EventRegistrationResponse> registrations =
            registrationRepository.findAllByEventId(eventId, pageable)
                .map(eventMapper::toResponse);
        return PageResponse.from(registrations);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<EventRegistrationResponse> getMyRegistrations(
        Pageable pageable,
        Authentication authentication
    ) {
        User volunteerUser = findCurrentUser(authentication);
        VolunteerProfile volunteer = volunteerRepository.findByUserId(volunteerUser.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Volunteer profile not found"));
        Page<EventRegistrationResponse> registrations =
            registrationRepository.findAllByVolunteerProfileId(
                volunteer.getId(),
                pageable
            ).map(eventMapper::toResponse);
        return PageResponse.from(registrations);
    }

    @Override
    @Transactional
    public EventRegistrationResponse updateRegistrationStatus(
        Long eventId,
        Long registrationId,
        EventRegistrationStatusUpdateRequest request,
        Authentication authentication
    ) {
        if (request.status() != RegistrationStatus.APPROVED
            && request.status() != RegistrationStatus.REJECTED) {
            throw new BusinessRuleException("Registration status must be APPROVED or REJECTED");
        }

        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        User currentUser = findCurrentUser(authentication);
        assertCanManage(event, currentUser);
        EventRegistration registration = findRegistration(eventId, registrationId);
        if (registration.getRegistrationStatus() != RegistrationStatus.PENDING) {
            throw new BusinessRuleException("Only pending registrations can be reviewed");
        }

        registration.setRegistrationStatus(request.status());
        registration.setReviewedAt(LocalDateTime.now());
        registration.setReviewedBy(currentUser);
        if (request.status() == RegistrationStatus.REJECTED
            && event.getStatus() == EventStatus.FULL) {
            event.setStatus(EventStatus.OPEN);
        }
        return eventMapper.toResponse(registration);
    }

    @Override
    @Transactional
    public EventRegistrationResponse updateAttendance(
        Long eventId,
        Long registrationId,
        AttendanceUpdateRequest request,
        Authentication authentication
    ) {
        if (request.status() == AttendanceStatus.NOT_RECORDED) {
            throw new BusinessRuleException("Attendance must be PRESENT or ABSENT");
        }

        Event event = findEvent(eventId);
        assertCanManage(event, findCurrentUser(authentication));
        EventRegistration registration = findRegistration(eventId, registrationId);
        if (registration.getRegistrationStatus() != RegistrationStatus.APPROVED) {
            throw new BusinessRuleException("Attendance requires an approved registration");
        }
        registration.setAttendance(request.status());
        return eventMapper.toResponse(registration);
    }

    @Override
    @Transactional
    public void cancelRegistration(
        Long eventId,
        Long registrationId,
        Authentication authentication
    ) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        EventRegistration registration = findRegistration(eventId, registrationId);
        User currentUser = findCurrentUser(authentication);
        boolean owner = registration.getVolunteerProfile().getUser().getEmail()
            .equals(currentUser.getEmail());
        if (!owner && !canManage(event, currentUser)) {
            throw new AccessDeniedException("You cannot cancel this registration");
        }
        if (registration.getRegistrationStatus() == RegistrationStatus.CANCELLED
            || registration.getRegistrationStatus() == RegistrationStatus.REJECTED) {
            throw new BusinessRuleException("This registration is already closed");
        }

        registration.setRegistrationStatus(RegistrationStatus.CANCELLED);
        if (event.getStatus() == EventStatus.FULL) {
            event.setStatus(EventStatus.OPEN);
        }
    }

    private Event findEvent(Long id) {
        return eventRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
    }

    private EventRegistration findRegistration(Long eventId, Long registrationId) {
        EventRegistration registration = registrationRepository.findById(registrationId)
            .orElseThrow(() -> new ResourceNotFoundException("Registration not found"));
        if (!registration.getEvent().getId().equals(eventId)) {
            throw new ResourceNotFoundException("Registration does not belong to this event");
        }
        return registration;
    }

    private User findCurrentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
            .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
    }

    private long countActiveRegistrations(Long eventId) {
        return registrationRepository.countByEventIdAndRegistrationStatusIn(
            eventId,
            ACTIVE_REGISTRATION_STATUSES
        );
    }

    private void assertManagerRole(User user) {
        if (user.getRole() != UserRole.ADMIN
            && user.getRole() != UserRole.NGO_COORDINATOR) {
            throw new AccessDeniedException(
                "Only administrators and coordinators can manage events"
            );
        }
    }

    private void assertCanManage(Event event, User currentUser) {
        if (!canManage(event, currentUser)) {
            throw new AccessDeniedException("You cannot manage this event");
        }
    }

    private boolean canManage(Event event, User currentUser) {
        if (currentUser.getRole() == UserRole.ADMIN) {
            return true;
        }
        return currentUser.getRole() == UserRole.NGO_COORDINATOR
            && event.getCoordinator().getId().equals(currentUser.getId());
    }

    private void assertEditable(Event event) {
        if (event.getStatus() == EventStatus.FULL
            || event.getStatus() == EventStatus.COMPLETED
            || event.getStatus() == EventStatus.CANCELLED) {
            throw new BusinessRuleException("This event cannot be updated");
        }
    }

    private void validateStatusTransition(
        Event event,
        EventStatus nextStatus,
        long activeRegistrations
    ) {
        boolean allowed = switch (event.getStatus()) {
            case DRAFT -> nextStatus == EventStatus.OPEN
                || nextStatus == EventStatus.CANCELLED;
            case OPEN -> nextStatus == EventStatus.FULL
                || nextStatus == EventStatus.COMPLETED
                || nextStatus == EventStatus.CANCELLED;
            case FULL -> nextStatus == EventStatus.OPEN
                || nextStatus == EventStatus.COMPLETED
                || nextStatus == EventStatus.CANCELLED;
            case COMPLETED, CANCELLED -> false;
        };
        if (!allowed) {
            throw new BusinessRuleException(
                "Invalid event status transition from "
                    + event.getStatus() + " to " + nextStatus
            );
        }
        if (nextStatus == EventStatus.FULL && activeRegistrations < event.getCapacity()) {
            throw new BusinessRuleException("Event is not at capacity");
        }
        if (nextStatus == EventStatus.OPEN
            && event.getStatus() == EventStatus.FULL
            && activeRegistrations >= event.getCapacity()) {
            throw new BusinessRuleException("Event remains at capacity");
        }
    }

    private String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }
}
