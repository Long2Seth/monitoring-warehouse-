package com.dashboardmonitoring.feature.user.dto;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String uuid,
        String username,
        String gender,
        String profileImage,
        String role
) {
}