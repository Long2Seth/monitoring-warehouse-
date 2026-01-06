package com.dashboardmonitoring.security;

import com.dashboardmonitoring.doamin.User;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.*;

@Getter
@Setter
@NoArgsConstructor
public class CustomUserDetails implements UserDetails {
    private User user;
    private String rawPassword;
    private String username; // For refresh tokens

    public CustomUserDetails(User user, String rawPassword) {
        this.rawPassword = rawPassword;
        this.user = user;
        if (user != null) {
            this.username = user.getUsername();
        }
    }

    // Method to get role of user
    public Set<String> getRoles() {
        Set<String> roles = new HashSet<>();
        if (user != null && user.getRole() != null) {
            roles.add(user.getRole().getName());
        }
        return roles;
    }

    public String getUserUuid() {
        return user != null ? user.getUuid() : null;
    }

    public String getUserUsername() {
        return user != null ? user.getUsername() : username;
    }

    // Make the proper format for the authorities
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();

        // Add role-based authority for access tokens
        if (user != null && user.getRole() != null) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().getName()));
        }

        return authorities;
    }

    @Override
    public String getPassword() {
        return user != null ? user.getPassword() : null;
    }

    @Override
    public String getUsername() {
        return user != null ? user.getUsername() : username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return user != null && user.isAccountNonExpired();
    }

    @Override
    public boolean isAccountNonLocked() {
        return user != null && user.isAccountNonLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return user != null && user.isCredentialsNonExpired();
    }

    @Override
    public boolean isEnabled() {
        return user != null && (user.getIsDeleted() == null || !user.getIsDeleted());
    }
}