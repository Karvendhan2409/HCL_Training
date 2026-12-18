package com.ngo.dto.request;

import com.ngo.model.AttendanceStatus;
import jakarta.validation.constraints.NotNull;

public record AttendanceUpdateRequest(
    @NotNull(message = "Attendance status is required")
    AttendanceStatus status
) {
}
