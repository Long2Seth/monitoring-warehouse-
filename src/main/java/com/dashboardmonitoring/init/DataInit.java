package com.dashboardmonitoring.init;

import com.dashboardmonitoring.doamin.Role;
import com.dashboardmonitoring.doamin.User;
import com.dashboardmonitoring.feature.role.RoleRepository;
import com.dashboardmonitoring.feature.user.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInit {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @PostConstruct
    private void initializeData() {
        initializeRoles();
        initializeUsers();
    }

    private void initializeRoles() {
        if (roleRepository.count() == 0) {
            Role roleAdmin = new Role();
            roleAdmin.setName("ADMIN");
            roleAdmin.setDescription("Administrator role");
            roleRepository.save(roleAdmin);

            Role roleUser = new Role();
            roleUser.setName("USER");
            roleUser.setDescription("Standard user role");
            roleRepository.save(roleUser);

            log.info("Roles initialized.");
        }
    }

    private void initializeUsers() {
        // Check if admin user already exists
        Optional<User> existingAdmin = userRepository.findByUsername("admin");

        if (existingAdmin.isEmpty()) {
            Optional<Role> adminRole = roleRepository.findByName("ADMIN");

            if (adminRole.isPresent()) {
                User adminUser = new User();
                adminUser.setUsername("admin");
                adminUser.setPassword(passwordEncoder.encode("Admin@12345"));
                adminUser.setRole(adminRole.get());

                // Set required fields from your User entity
                adminUser.setUuid(java.util.UUID.randomUUID().toString());
                adminUser.setGender("MALE");
                adminUser.setAccountNonExpired(true);
                adminUser.setAccountNonLocked(true);
                adminUser.setCredentialsNonExpired(true);
                adminUser.setIsDeleted(false);
                adminUser.setIsChangePassword(false);

                userRepository.save(adminUser);
                log.info("Admin user created.");
            } else {
                log.error("Admin role not found. Unable to create admin user.");
            }
        } else {
            log.info("Admin user already exists.");
        }
    }
}