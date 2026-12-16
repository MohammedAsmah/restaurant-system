
package com.restaurant_system.identity.application;

import com.restaurant_system.identity.domain.StaffUser;
import com.restaurant_system.identity.infrastructure.StaffUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
public class StaffUserService {

    private final StaffUserRepository staffUserRepository;
    private final PasswordEncoder passwordEncoder;

    public StaffUserService(
            StaffUserRepository staffUserRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.staffUserRepository = staffUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UUID createCashier(
            String username,
            String fullName,
            String email,
            String rawPassword
    ) {

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name is required");
        }

        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        username = username.trim();
        fullName = fullName.trim();

        if (!username.matches("^[A-Za-z0-9._-]{3,30}$")) {
            throw new IllegalArgumentException(
                    "Username must be 3-30 characters and contain only letters, numbers, dots, underscores or hyphens"
            );
        }

        if (fullName.length() > 150) {
            throw new IllegalArgumentException("Full name is too long");
        }

        // Email is optional for cashiers.
        if (email != null && !email.isBlank()) {
            email = email.trim().toLowerCase(Locale.ROOT);

            if (email.length() > 255) {
                throw new IllegalArgumentException("Email is too long");
            }

            if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                throw new IllegalArgumentException("Invalid email address");
            }

            if (staffUserRepository.existsByEmail(email)) {
                throw new IllegalStateException("Email already exists");
            }
        } else {
            email = null;
        }

        if (staffUserRepository.existsByUsername(username)) {
            throw new IllegalStateException("Username already exists");
        }

        String hashedPassword = passwordEncoder.encode(rawPassword);

        StaffUser cashier = new StaffUser(
                username,
                email,
                hashedPassword,
                fullName
        );

        StaffUser savedUser = staffUserRepository.save(cashier);

        return savedUser.getId();
    }

    public Optional<StaffUser> findById(UUID id) {
        return staffUserRepository.findById(id);
    }

    public Optional<StaffUser> findByUsername(String username) {
        return staffUserRepository.findByUsername(username);
    }

    public Optional<StaffUser> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }

        return staffUserRepository.findByEmail(
                email.trim().toLowerCase(Locale.ROOT)
        );
    }

    public boolean usernameExists(String username) {
        if (username == null || username.isBlank()) {
            return false;
        }

        return staffUserRepository.existsByUsername(username.trim());
    }

    public boolean emailExists(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }

        return staffUserRepository.existsByEmail(
                email.trim().toLowerCase(Locale.ROOT)
        );
    }
}
