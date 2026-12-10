package com.time.usermanagement.service.impl;

import com.time.usermanagement.dto.UserRequestDto;
import com.time.usermanagement.dto.UserResponseDto;
import com.time.usermanagement.exception.DuplicateEmailException;
import com.time.usermanagement.exception.InvalidUserDataException;
import com.time.usermanagement.exception.UserNotFoundException;
import com.time.usermanagement.model.User;
import com.time.usermanagement.model.UserRole;
import com.time.usermanagement.service.UserService;
import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9+\\-()\\s]{7,20}$");

    private final Map<Long, User> userStore = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final Clock clock;

    public UserServiceImpl(Clock clock) {
        this.clock = clock;
    }

    @Override
    public UserResponseDto createUser(UserRequestDto request) {
        validateRequest(request);
        String normalizedEmail = normalizeEmail(request.getEmail());
        ensureUniqueEmail(normalizedEmail, null);

        Instant now = clock.instant();
        Long id = idGenerator.getAndIncrement();
        User user = new User(
                id,
                request.getFullName().trim(),
                normalizedEmail,
                normalizeOptionalPhone(request.getPhone()),
                request.getRole() != null ? request.getRole() : UserRole.USER,
                request.getActive() != null ? request.getActive() : true,
                now,
                now
        );
        userStore.put(id, user);
        return UserResponseDto.fromEntity(user);
    }

    @Override
    public List<UserResponseDto> getAllUsers() {
        return userStore.values().stream()
                .sorted(Comparator.comparing(User::getId))
                .map(UserResponseDto::fromEntity)
                .toList();
    }

    @Override
    public UserResponseDto getUserById(Long id) {
        return UserResponseDto.fromEntity(findUserOrThrow(id));
    }

    @Override
    public UserResponseDto updateUser(Long id, UserRequestDto request) {
        User existing = findUserOrThrow(id);
        validateRequest(request);
        String normalizedEmail = normalizeEmail(request.getEmail());
        ensureUniqueEmail(normalizedEmail, id);

        existing.setFullName(request.getFullName().trim());
        existing.setEmail(normalizedEmail);
        existing.setPhone(normalizeOptionalPhone(request.getPhone()));
        if (request.getRole() != null) {
            existing.setRole(request.getRole());
        }
        if (request.getActive() != null) {
            existing.setActive(request.getActive());
        }
        existing.setUpdatedAt(clock.instant());
        return UserResponseDto.fromEntity(existing);
    }

    @Override
    public UserResponseDto toggleUserStatus(Long id, Boolean active) {
        User existing = findUserOrThrow(id);
        boolean nextStatus = active != null ? active : !existing.isActive();
        existing.setActive(nextStatus);
        existing.setUpdatedAt(clock.instant());
        return UserResponseDto.fromEntity(existing);
    }

    @Override
    public void deleteUser(Long id) {
        if (userStore.remove(id) == null) {
            throw new UserNotFoundException(id);
        }
    }

    @Override
    public List<UserResponseDto> searchUsers(String query) {
        if (query == null || query.isBlank()) {
            return getAllUsers();
        }
        String term = query.trim().toLowerCase(Locale.ROOT);
        return userStore.values().stream()
                .filter(u -> u.getFullName().toLowerCase(Locale.ROOT).contains(term)
                        || u.getEmail().toLowerCase(Locale.ROOT).contains(term))
                .sorted(Comparator.comparing(User::getId))
                .map(UserResponseDto::fromEntity)
                .toList();
    }

    @Override
    public List<UserResponseDto> getUsersByRole(UserRole role) {
        if (role == null) {
            return getAllUsers();
        }
        return userStore.values().stream()
                .filter(u -> u.getRole() == role)
                .sorted(Comparator.comparing(User::getId))
                .map(UserResponseDto::fromEntity)
                .toList();
    }

    @Override
    public boolean isEmpty() {
        return userStore.isEmpty();
    }

    private User findUserOrThrow(Long id) {
        if (id == null) {
            throw new InvalidUserDataException("Validation failed.", Map.of("id", "User ID is required."));
        }
        User user = userStore.get(id);
        if (user == null) {
            throw new UserNotFoundException(id);
        }
        return user;
    }

    private void validateRequest(UserRequestDto request) {
        if (request == null) {
            throw new InvalidUserDataException("Request body must not be empty.", Map.of());
        }
        Map<String, String> errors = new LinkedHashMap<>();
        if (request.getFullName() == null || request.getFullName().trim().length() < 2) {
            errors.put("fullName", "Full name must contain at least 2 characters.");
        }
        String email = request.getEmail() == null ? "" : request.getEmail().trim();
        if (email.isEmpty() || !EMAIL_PATTERN.matcher(email).matches()) {
            errors.put("email", "A valid email address is required.");
        }
        if (request.getPhone() != null && !request.getPhone().isBlank()
                && !PHONE_PATTERN.matcher(request.getPhone().trim()).matches()) {
            errors.put("phone", "Phone number format is invalid.");
        }
        if (!errors.isEmpty()) {
            throw new InvalidUserDataException("User validation failed.", errors);
        }
    }

    private void ensureUniqueEmail(String normalizedEmail, Long excludedUserId) {
        boolean exists = userStore.values().stream()
                .anyMatch(u -> !u.getId().equals(excludedUserId)
                        && u.getEmail().equalsIgnoreCase(normalizedEmail));
        if (exists) {
            throw new DuplicateEmailException(normalizedEmail);
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeOptionalPhone(String phone) {
        return (phone == null || phone.isBlank()) ? null : phone.trim();
    }
}
