package com.ngo.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record VolunteerRequest(
    @Size(max = 500, message = "Skills summary must not exceed 500 characters")
    String skillsSummary,

    @Size(max = 500, message = "Interests must not exceed 500 characters")
    String interests,

    @Size(max = 500, message = "Availability must not exceed 500 characters")
    String availability,

    @NotNull(message = "Skills are required")
    @Size(max = 20, message = "A volunteer can have at most 20 skills")
    Set<
        @NotBlank(message = "Skill names cannot be blank")
        @Size(max = 100, message = "Skill names must not exceed 100 characters")
        String
    > skills
) {
}
