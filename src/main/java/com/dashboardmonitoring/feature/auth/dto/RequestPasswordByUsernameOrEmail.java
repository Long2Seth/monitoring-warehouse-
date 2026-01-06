package com.dashboardmonitoring.feature.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record RequestPasswordByUsernameOrEmail(

        @NotBlank( message = "Username or email is required")
        String usernameOrEmail
) {
}
