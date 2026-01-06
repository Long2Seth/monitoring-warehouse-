package com.dashboardmonitoring.security;

import com.dashboardmonitoring.feature.auth.dto.AuthResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
@Slf4j
public class TokenGenerator {

    private final JwtEncoder jwtAccessTokenEncoder;
    private final JwtEncoder jwtRefreshTokenEncoder;

    public TokenGenerator(@Qualifier("jwtAccessTokenEncoder") JwtEncoder jwtAccessTokenEncoder,
                          @Qualifier("jwtRefreshTokenEncoder") JwtEncoder jwtRefreshTokenEncoder) {
        this.jwtAccessTokenEncoder = jwtAccessTokenEncoder;
        this.jwtRefreshTokenEncoder = jwtRefreshTokenEncoder;
    }

    private String createAccessToken(Authentication authentication) {
        if (!(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new BadCredentialsException("Invalid authentication principal");
        }

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("DASHBOARD-MONITORING")
                .issuedAt(now)
                .expiresAt(now.plus(15, ChronoUnit.MINUTES)) // 15 minutes expiration
                .subject(userDetails.getUsername())
                .claim("roles", userDetails.getRoles())
                .build();

        return jwtAccessTokenEncoder.encode(JwtEncoderParameters.from(claims))
                .getTokenValue();
    }

    private String createRefreshToken(Authentication authentication) {
        if (!(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new BadCredentialsException("Invalid authentication principal");
        }

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("DASHBOARD-MONITORING")
                .issuedAt(now)
                .expiresAt(now.plus(7, ChronoUnit.DAYS)) // 7 days expiration
                .subject(userDetails.getUsername())
                .claim("type", "refresh")
                .build();

        return jwtRefreshTokenEncoder.encode(JwtEncoderParameters.from(claims))
                .getTokenValue();
    }

    public AuthResponse generateTokens(Authentication authentication) {
        String accessToken = createAccessToken(authentication);
        String refreshToken = createRefreshToken(authentication);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }
}