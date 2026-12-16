
package com.restaurant_system.identity.infrastructure;

import com.restaurant_system.identity.domain.StaffUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface StaffUserRepository
        extends JpaRepository<StaffUser, UUID> {

    Optional<StaffUser> findByUsername(String username);

    boolean existsByUsername(String username);

    Optional<StaffUser> findByEmail(String email);

    boolean existsByEmail(String email);
}
