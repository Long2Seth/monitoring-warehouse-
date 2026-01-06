package com.dashboardmonitoring.feature.auth;


import com.dashboardmonitoring.feature.auth.dto.AuthRequest;
import com.dashboardmonitoring.feature.auth.dto.AuthResponse;
import com.dashboardmonitoring.feature.auth.dto.RefreshTokenRequest;


public interface AuthService {

    AuthResponse login(AuthRequest request);


    AuthResponse refreshToken(RefreshTokenRequest request);

}
