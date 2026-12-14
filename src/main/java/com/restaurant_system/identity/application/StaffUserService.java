package com.restaurant_system.identity.application;

import com.restaurant_system.identity.domain.StaffUser;
import com.restaurant_system.identity.infrastructure.StaffUserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class StaffUserService {

    private final StaffUserRepository staffUserRepository;

    public StaffUserService(StaffUserRepository staffUserRepository) {
        this.staffUserRepository = staffUserRepository;
    }

    public Optional<StaffUser> findById(UUID id) {
        return staffUserRepository.findById(id);
    }

    public Optional<StaffUser> findByEmail(String email) {
        return staffUserRepository.findByEmail(email);
    }

    public boolean emailExists(String email) {
        return staffUserRepository.existsByEmail(email);
    }
}