package com.dashboardmonitoring.feature.auth;

import com.dashboardmonitoring.config.redis.RefreshTokenService;
import com.dashboardmonitoring.feature.auth.dto.AuthRequest;
import com.dashboardmonitoring.feature.auth.dto.AuthResponse;
import com.dashboardmonitoring.feature.auth.dto.RefreshTokenRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@RequestBody RefreshTokenRequest request) {
        return authService.refreshToken(request);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody RefreshTokenRequest request) {
        refreshTokenService.confirmRefreshTokenUsage(request.refreshToken());
        return ResponseEntity.ok().build();
    }
}