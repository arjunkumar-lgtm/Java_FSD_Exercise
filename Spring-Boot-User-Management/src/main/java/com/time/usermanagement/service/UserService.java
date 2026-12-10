package com.time.usermanagement.service;

import com.time.usermanagement.dto.UserRequestDto;
import com.time.usermanagement.dto.UserResponseDto;
import com.time.usermanagement.model.UserRole;
import java.util.List;

public interface UserService {

    UserResponseDto createUser(UserRequestDto request);

    List<UserResponseDto> getAllUsers();

    UserResponseDto getUserById(Long id);

    UserResponseDto updateUser(Long id, UserRequestDto request);

    UserResponseDto toggleUserStatus(Long id, Boolean active);

    void deleteUser(Long id);

    List<UserResponseDto> searchUsers(String query);

    List<UserResponseDto> getUsersByRole(UserRole role);

    boolean isEmpty();
}
