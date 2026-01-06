package com.dashboardmonitoring.feature.user.dto;

public record UserRequest(

        String username,
        String email,
        String password,
        String role_id
) {
}
