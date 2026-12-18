package com.ngo.dto.request;

import com.ngo.model.UserRole;
import jakarta.validation.constraints.NotNull;

public record UserRoleUpdateRequest(
    @NotNull(message = "Role is required")
    UserRole role
) {
}
