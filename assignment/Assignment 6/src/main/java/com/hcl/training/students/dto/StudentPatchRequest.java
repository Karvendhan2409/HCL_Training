package com.hcl.training.students.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record StudentPatchRequest(
    @Pattern(regexp = ".*\\S.*", message = "must not be blank") @Size(max = 80) String firstName,
    @Pattern(regexp = ".*\\S.*", message = "must not be blank") @Size(max = 80) String lastName,
    @Pattern(regexp = ".*\\S.*", message = "must not be blank") @Email @Size(max = 254) String email,
    @Pattern(regexp = ".*\\S.*", message = "must not be blank") @Size(max = 120) String course,
    @Min(1) @Max(120) Integer age
) {
    public boolean hasChanges() {
        return firstName != null
            || lastName != null
            || email != null
            || course != null
            || age != null;
    }
}
