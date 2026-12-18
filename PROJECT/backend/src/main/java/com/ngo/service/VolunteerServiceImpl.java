package com.ngo.service;

import com.ngo.dto.request.VolunteerApprovalRequest;
import com.ngo.dto.request.VolunteerRequest;
import com.ngo.dto.response.PageResponse;
import com.ngo.dto.response.VolunteerResponse;
import com.ngo.exception.BusinessRuleException;
import com.ngo.exception.DuplicateResourceException;
import com.ngo.exception.ResourceNotFoundException;
import com.ngo.model.Skill;
import com.ngo.model.User;
import com.ngo.model.UserRole;
import com.ngo.model.VolunteerApplicationStatus;
import com.ngo.model.NotificationType;
import com.ngo.model.VolunteerProfile;
import com.ngo.repository.SkillRepository;
import com.ngo.repository.UserRepository;
import com.ngo.repository.VolunteerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class VolunteerServiceImpl implements VolunteerService {

    private final VolunteerRepository volunteerRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final VolunteerMapper volunteerMapper;
    private final NotificationService notificationService;

    public VolunteerServiceImpl(
        VolunteerRepository volunteerRepository,
        UserRepository userRepository,
        SkillRepository skillRepository,
        VolunteerMapper volunteerMapper,
        NotificationService notificationService
    ) {
        this.volunteerRepository = volunteerRepository;
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
        this.volunteerMapper = volunteerMapper;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public VolunteerResponse create(
        VolunteerRequest request,
        Authentication authentication
    ) {
        String email = authentication.getName();
        User user = findUser(email);
        if (volunteerRepository.existsByUserId(user.getId())) {
            throw new DuplicateResourceException("A volunteer profile already exists");
        }

        VolunteerProfile profile = new VolunteerProfile(
            user,
            normalizeNullable(request.skillsSummary()),
            normalizeNullable(request.interests()),
            normalizeNullable(request.availability()),
            VolunteerApplicationStatus.PENDING
        );
        profile.replaceSkills(findOrCreateSkills(request.skills()));
        return volunteerMapper.toResponse(volunteerRepository.save(profile));
    }

    @Override
    @Transactional
    public VolunteerResponse update(
        VolunteerRequest request,
        Authentication authentication
    ) {
        VolunteerProfile profile = findByUserEmail(authentication.getName());
        profile.setSkillsSummary(normalizeNullable(request.skillsSummary()));
        profile.setInterests(normalizeNullable(request.interests()));
        profile.setAvailability(normalizeNullable(request.availability()));
        profile.replaceSkills(findOrCreateSkills(request.skills()));
        return volunteerMapper.toResponse(profile);
    }

    @Override
    @Transactional(readOnly = true)
    public VolunteerResponse getMyProfile(Authentication authentication) {
        return volunteerMapper.toResponse(findByUserEmail(authentication.getName()));
    }

    @Override
    @Transactional(readOnly = true)
    public VolunteerResponse getById(Long id) {
        VolunteerProfile profile = volunteerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Volunteer profile not found"));
        return volunteerMapper.toResponse(profile);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<VolunteerResponse> getAll(
        VolunteerApplicationStatus status,
        Pageable pageable
    ) {
        Page<VolunteerResponse> profiles = status == null
            ? volunteerRepository.findAll(pageable).map(volunteerMapper::toResponse)
            : volunteerRepository.findAllByApprovalStatus(status, pageable)
                .map(volunteerMapper::toResponse);
        return PageResponse.from(profiles);
    }

    @Override
    @Transactional
    public VolunteerResponse updateApproval(
        Long id,
        VolunteerApprovalRequest request,
        Authentication authentication
    ) {
        if (request.status() != VolunteerApplicationStatus.APPROVED
            && request.status() != VolunteerApplicationStatus.REJECTED) {
            throw new BusinessRuleException("Approval status must be APPROVED or REJECTED");
        }

        VolunteerProfile profile = volunteerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Volunteer profile not found"));
        if (profile.getApprovalStatus() != VolunteerApplicationStatus.PENDING) {
            throw new BusinessRuleException("Only pending applications can be reviewed");
        }

        User reviewer = findUser(authentication.getName());
        if (reviewer.getRole() != UserRole.ADMIN
            && reviewer.getRole() != UserRole.NGO_COORDINATOR) {
            throw new BusinessRuleException("Only administrators and coordinators can review applications");
        }

        profile.setApprovalStatus(request.status());
        profile.setApprovedAt(LocalDateTime.now());
        profile.setApprovedBy(reviewer);
        notificationService.create(
            profile.getUser(),
            "Volunteer application " + request.status().name().toLowerCase(),
            "Your volunteer application was " + request.status().name().toLowerCase() + " by " + reviewer.getName() + ".",
            NotificationType.VOLUNTEER
        );
        return volunteerMapper.toResponse(profile);
    }

    private VolunteerProfile findByUserEmail(String email) {
        User user = findUser(email);
        return volunteerRepository.findByUserId(user.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Volunteer profile not found"));
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
    }

    private Set<Skill> findOrCreateSkills(Set<String> requestedSkills) {
        Map<String, String> uniqueNames = new LinkedHashMap<>();
        requestedSkills.forEach(skillName -> {
            String normalizedName = skillName.trim();
            uniqueNames.putIfAbsent(normalizedName.toLowerCase(Locale.ROOT), normalizedName);
        });

        Set<Skill> skills = new LinkedHashSet<>();
        uniqueNames.values().forEach(name -> {
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> skillRepository.save(new Skill(name)));
            skills.add(skill);
        });
        return skills;
    }

    private String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }
}
