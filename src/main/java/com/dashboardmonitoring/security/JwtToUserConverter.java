package com.dashboardmonitoring.security;

import com.dashboardmonitoring.doamin.User;
import com.dashboardmonitoring.feature.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class JwtToUserConverter implements Converter<Jwt, UsernamePasswordAuthenticationToken> {

    private final UserRepository userRepository;

    @Override
    public UsernamePasswordAuthenticationToken convert(Jwt jwt) {
        try {

            // For refresh tokens, we only need to validate the signature and expiration
            // We don't need to load the full user details
            if ("refresh".equals(jwt.getClaimAsString("type"))) {

                // Create a minimal authentication for refresh tokens
                CustomUserDetails userDetails = new CustomUserDetails();
                userDetails.setUsername(jwt.getSubject());

                return new UsernamePasswordAuthenticationToken(
                        userDetails,
                        jwt,
                        userDetails.getAuthorities()
                );
            }

            // For access tokens, load the full user details
            User user = userRepository.findByUsername(jwt.getSubject())
                    .orElseThrow(() -> {
                        return new BadCredentialsException("User not found");
                    });

            CustomUserDetails userDetails = new CustomUserDetails();
            userDetails.setUser(user);

            return new UsernamePasswordAuthenticationToken(
                    userDetails,
                    jwt,
                    userDetails.getAuthorities()
            );

        } catch (Exception e) {
            throw new BadCredentialsException("Invalid token");
        }
    }
}