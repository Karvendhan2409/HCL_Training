package com.ngo.service;

import com.ngo.dto.response.VolunteerResponse;
import com.ngo.model.Skill;
import com.ngo.model.VolunteerProfile;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.stream.Collectors;

@Component
public class VolunteerMapper {

    public VolunteerResponse toResponse(VolunteerProfile profile) {
        return new VolunteerResponse(
            profile.getId(),
            profile.getUser().getId(),
            profile.getUser().getName(),
            profile.getUser().getEmail(),
            profile.getSkillsSummary(),
            profile.getInterests(),
            profile.getAvailability(),
            profile.getApprovalStatus(),
            profile.getApprovedAt(),
            profile.getApprovedBy() == null ? null : profile.getApprovedBy().getName(),
            profile.getSkills().stream()
                .map(Skill::getName)
                .sorted(Comparator.naturalOrder())
                .collect(Collectors.toCollection(LinkedHashSet::new))
        );
    }
}
