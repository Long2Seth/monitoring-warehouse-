package com.dashboardmonitoring.feature.auth;

import com.dashboardmonitoring.config.redis.RefreshTokenService;
import com.dashboardmonitoring.feature.auth.dto.AuthRequest;
import com.dashboardmonitoring.feature.auth.dto.AuthResponse;
import com.dashboardmonitoring.feature.auth.dto.RefreshTokenRequest;
import com.dashboardmonitoring.feature.user.UserRepository;
import com.dashboardmonitoring.security.CustomUserDetails;
import com.dashboardmonitoring.security.TokenGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jwt.JwtValidationException;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final DaoAuthenticationProvider daoAuthenticationProvider;
    private final JwtAuthenticationProvider refreshTokenAuthProvider;
    private final UserRepository userRepository;
    private final TokenGenerator tokenGenerator;
    private final RefreshTokenService refreshTokenService;

    @Override
    public AuthResponse login(AuthRequest request) {
        try {
            log.info("Attempting login for username: {}", request.username());

            Authentication authentication = daoAuthenticationProvider.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.username(),
                            request.password()
                    )
            );

            AuthResponse tokens = tokenGenerator.generateTokens(authentication);
            log.info("Login successful for user: {}", request.username());
            return tokens;

        } catch (AuthenticationException ex) {
            log.error("Authentication failed for user: {}", request.username(), ex);
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid credentials"
            );
        }
    }

    @Override
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.refreshToken();
        log.debug("Processing refresh token request");

        try {
            // Step 1: Check if token is already used
            if (refreshTokenService.isRefreshTokenUsed(refreshToken)) {
                log.warn("Attempted to reuse refresh token");
                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Refresh token has been revoked or already used"
                );
            }

            // Step 2: Try to mark token as processing
            if (!refreshTokenService.markRefreshTokenAsProcessing(refreshToken)) {
                log.warn("Concurrent refresh token use detected");
                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Token is being processed, please try again"
                );
            }

            try {
                // Step 3: Validate refresh token
                BearerTokenAuthenticationToken bearerToken =
                        new BearerTokenAuthenticationToken(refreshToken);
                Authentication authentication = refreshTokenAuthProvider.authenticate(bearerToken);

                // Step 4: Generate new tokens
                AuthResponse newTokens = tokenGenerator.generateTokens(authentication);

                // Step 5: Mark old token as used
                refreshTokenService.confirmRefreshTokenUsage(refreshToken);

                log.info("Refresh token rotated successfully for user: {}",
                        authentication.getName());
                return newTokens;

            } catch (Exception e) {
                // Release processing lock on any error
                refreshTokenService.releaseProcessingLock(refreshToken);
                throw e;
            }

        } catch (AuthenticationException | JwtValidationException e) {
            log.error("Refresh token validation failed", e);
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid refresh token"
            );
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error processing refresh token", e);
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Token refresh failed"
            );
        }
    }

}