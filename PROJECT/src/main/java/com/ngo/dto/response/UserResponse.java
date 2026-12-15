package com.ngo.dto.response;

import com.ngo.model.UserRole;

public record UserResponse(
    Long id,
    String name,
    String email,
    UserRole role
) {
}
