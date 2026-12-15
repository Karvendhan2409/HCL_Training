package com.ngo.dto.response;

import com.ngo.model.VolunteerApplicationStatus;

import java.time.LocalDateTime;
import java.util.Set;

public record VolunteerResponse(
    Long id,
    Long userId,
    String name,
    String email,
    String skillsSummary,
    String interests,
    String availability,
    VolunteerApplicationStatus approvalStatus,
    LocalDateTime approvedAt,
    String approvedByName,
    Set<String> skills
) {
}
