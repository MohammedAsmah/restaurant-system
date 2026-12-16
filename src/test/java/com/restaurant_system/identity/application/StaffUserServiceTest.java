
package com.restaurant_system.identity.application;

import com.restaurant_system.identity.domain.AccountStatus;
import com.restaurant_system.identity.domain.StaffRole;
import com.restaurant_system.identity.domain.StaffUser;
import com.restaurant_system.identity.infrastructure.StaffUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import java.util.UUID;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StaffUserServiceTest {

    @Mock
    private StaffUserRepository staffUserRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private StaffUserService staffUserService;


    @Test
    void shouldCreateCashierWithoutEmail() {
        StaffUser cashier = new StaffUser(
                "Cashier02",
                null,
                "hashed-password",
                "Cashier Two"
        );

        when(passwordEncoder.encode("password123"))
                .thenReturn("hashed-password");

        when(staffUserRepository.save(any(StaffUser.class)))
                .thenReturn(cashier);

        UUID result = staffUserService.createCashier(
                "Cashier02",
                "Cashier Two",
                null,
                "password123"
        );

        assertNotNull(result);

        ArgumentCaptor<StaffUser> captor =
                ArgumentCaptor.forClass(StaffUser.class);

        verify(staffUserRepository).save(captor.capture());

        assertNull(captor.getValue().getEmail());
        assertEquals(StaffRole.CASHIER, captor.getValue().getRole());
    }

    @Test
    void shouldCreateCashierWithHashedPassword() {

        when(staffUserRepository.existsByUsername("Cashier01"))
                .thenReturn(false);

        when(staffUserRepository.existsByEmail("cashier@test.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Password123"))
                .thenReturn("hashed-password");

        when(staffUserRepository.save(any(StaffUser.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var id = staffUserService.createCashier(
                "Cashier01",
                "John Smith",
                "Cashier@Test.com",
                "Password123"
        );

        ArgumentCaptor<StaffUser> captor =
                ArgumentCaptor.forClass(StaffUser.class);

        verify(staffUserRepository).save(captor.capture());

        StaffUser savedUser = captor.getValue();

        assertNotNull(id);
        assertEquals(id, savedUser.getId());
        assertEquals("Cashier01", savedUser.getUsername());
        assertEquals("John Smith", savedUser.getFullName());
        assertEquals("cashier@test.com", savedUser.getEmail());
        assertEquals("hashed-password", savedUser.getPasswordHash());
        assertEquals(AccountStatus.ACTIVE, savedUser.getStatus());
        assertEquals(StaffRole.CASHIER, savedUser.getRole());

        verify(passwordEncoder).encode("Password123");
    }

    @Test
    void shouldRejectDuplicateUsername() {

        when(staffUserRepository.existsByUsername("Cashier01"))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> staffUserService.createCashier(
                        "Cashier01",
                        "John Smith",
                        "cashier@test.com",
                        "Password123"
                )
        );

        verify(staffUserRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void shouldRejectDuplicateEmail() {

        when(staffUserRepository.existsByEmail("cashier@test.com"))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> staffUserService.createCashier(
                        "Cashier01",
                        "John Smith",
                        "cashier@test.com",
                        "Password123"
                )
        );

        verify(staffUserRepository, never()).save(any());
    }

    @Test
    void shouldRejectBlankPassword() {

        assertThrows(
                IllegalArgumentException.class,
                () -> staffUserService.createCashier(
                        "Cashier01",
                        "John Smith",
                        "cashier@test.com",
                        " "
                )
        );

        verify(staffUserRepository, never()).save(any());
    }

    @Test
    void shouldRejectInvalidUsername() {

        assertThrows(
                IllegalArgumentException.class,
                () -> staffUserService.createCashier(
                        "ca",
                        "John Smith",
                        "cashier@test.com",
                        "Password123"
                )
        );

        verify(staffUserRepository, never()).save(any());
    }
}
