package com.time.usermanagement.controller;

import com.time.usermanagement.dto.ApiResponse;
import com.time.usermanagement.dto.UserRequestDto;
import com.time.usermanagement.dto.UserResponseDto;
import com.time.usermanagement.model.UserRole;
import com.time.usermanagement.service.UserService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserResponseDto>> register(@RequestBody UserRequestDto payload) {
        UserResponseDto saved = users.createUser(payload);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("User registered.", saved));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponseDto>>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) UserRole role) {
        List<UserResponseDto> results;
        if (search != null && !search.isBlank()) {
            results = users.searchUsers(search);
        } else if (role != null) {
            results = users.getUsersByRole(role);
        } else {
            results = users.getAllUsers();
        }
        return ResponseEntity.ok(ApiResponse.ok("Users retrieved.", results));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponseDto>> details(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("User found.", users.getUserById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponseDto>> modify(
            @PathVariable Long id,
            @RequestBody UserRequestDto payload) {
        return ResponseEntity.ok(ApiResponse.ok("User modified.", users.updateUser(id, payload)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<UserResponseDto>> changeStatus(
            @PathVariable Long id,
            @RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(ApiResponse.ok("Status changed.", users.toggleUserStatus(id, active)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> remove(@PathVariable Long id) {
        users.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.ok("User removed.", null));
    }
}
