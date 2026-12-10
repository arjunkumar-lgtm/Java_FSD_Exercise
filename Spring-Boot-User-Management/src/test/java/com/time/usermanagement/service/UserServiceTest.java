package com.time.usermanagement.service;

import com.time.usermanagement.dto.UserRequestDto;
import com.time.usermanagement.dto.UserResponseDto;
import com.time.usermanagement.exception.DuplicateEmailException;
import com.time.usermanagement.exception.InvalidUserDataException;
import com.time.usermanagement.exception.UserNotFoundException;
import com.time.usermanagement.model.UserRole;
import com.time.usermanagement.service.impl.UserServiceImpl;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserServiceTest {

    private UserServiceImpl service;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC);
        service = new UserServiceImpl(fixedClock);
    }

    @Test
    void createAndRetrieveUser() {
        UserRequestDto req = new UserRequestDto(
                "Kavya Menon", "Kavya.Menon@Example.com", "+91-9811122233", UserRole.ADMIN, true);

        UserResponseDto created = service.createUser(req);

        assertThat(created.id()).isEqualTo(1L);
        assertThat(created.email()).isEqualTo("kavya.menon@example.com");
        assertThat(created.role()).isEqualTo(UserRole.ADMIN);
        assertThat(service.getUserById(1L).fullName()).isEqualTo("Kavya Menon");
    }

    @Test
    void duplicateEmailThrowsConflict() {
        service.createUser(new UserRequestDto("User One", "same@example.com", null, UserRole.USER, true));

        assertThatThrownBy(() -> service.createUser(
                new UserRequestDto("User Two", "SAME@example.com", null, UserRole.USER, true)))
                .isInstanceOf(DuplicateEmailException.class);
    }

    @Test
    void invalidInputThrowsValidationException() {
        assertThatThrownBy(() -> service.createUser(
                new UserRequestDto("A", "not-an-email", "abc", UserRole.USER, true)))
                .isInstanceOf(InvalidUserDataException.class)
                .satisfies(ex -> {
                    InvalidUserDataException err = (InvalidUserDataException) ex;
                    assertThat(err.getValidationErrors()).containsKeys("fullName", "email", "phone");
                });
    }

    @Test
    void updateToggleSearchFilterAndDeleteUser() {
        UserResponseDto first = service.createUser(
                new UserRequestDto("Meera Rao", "meera@example.com", null, UserRole.MODERATOR, true));
        service.createUser(
                new UserRequestDto("Vikram Das", "vikram@example.com", null, UserRole.USER, true));

        UserResponseDto updated = service.updateUser(
                first.id(),
                new UserRequestDto("Meera R.", "meera.r@example.com", "9876543210", UserRole.ADMIN, false));
        assertThat(updated.fullName()).isEqualTo("Meera R.");
        assertThat(updated.active()).isFalse();

        UserResponseDto toggled = service.toggleUserStatus(first.id(), null);
        assertThat(toggled.active()).isTrue();

        List<UserResponseDto> searched = service.searchUsers("vikram");
        assertThat(searched).hasSize(1);
        assertThat(searched.get(0).email()).isEqualTo("vikram@example.com");

        assertThat(service.getUsersByRole(UserRole.ADMIN)).hasSize(1);

        service.deleteUser(first.id());
        assertThatThrownBy(() -> service.getUserById(first.id()))
                .isInstanceOf(UserNotFoundException.class);
    }
}
