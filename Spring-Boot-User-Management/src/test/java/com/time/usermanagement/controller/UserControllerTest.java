package com.time.usermanagement.controller;

import com.time.usermanagement.dto.UserRequestDto;
import com.time.usermanagement.dto.UserResponseDto;
import com.time.usermanagement.exception.DuplicateEmailException;
import com.time.usermanagement.exception.UserNotFoundException;
import com.time.usermanagement.model.UserRole;
import com.time.usermanagement.service.UserService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    private UserResponseDto sampleUser() {
        Instant now = Instant.parse("2026-12-08T10:00:00Z");
        return new UserResponseDto(
                1L, "Aarav Sharma", "aarav@example.com", "+91-9876543210", UserRole.ADMIN, true, now, now);
    }

    @Test
    void postUserReturnsCreated() throws Exception {
        UserRequestDto request = new UserRequestDto(
                "Aarav Sharma", "aarav@example.com", "+91-9876543210", UserRole.ADMIN, true);
        when(userService.createUser(any())).thenReturn(sampleUser());

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("aarav@example.com"));
    }

    @Test
    void getUsersReturnsList() throws Exception {
        when(userService.getAllUsers()).thenReturn(List.of(sampleUser()));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].fullName").value("Aarav Sharma"));
    }

    @Test
    void getMissingUserReturns404() throws Exception {
        when(userService.getUserById(99L)).thenThrow(new UserNotFoundException(99L));

        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void duplicateEmailReturns409() throws Exception {
        UserRequestDto request = new UserRequestDto(
                "Aarav Sharma", "aarav@example.com", null, UserRole.USER, true);
        when(userService.createUser(any())).thenThrow(new DuplicateEmailException("aarav@example.com"));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void putPatchAndDeleteUserSucceed() throws Exception {
        UserRequestDto update = new UserRequestDto(
                "Aarav S.", "aarav@example.com", null, UserRole.MODERATOR, true);
        when(userService.updateUser(eq(1L), any())).thenReturn(sampleUser());
        when(userService.toggleUserStatus(1L, false)).thenReturn(sampleUser());
        doNothing().when(userService).deleteUser(1L);

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(patch("/api/users/1/status").param("active", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User removed."));
    }
}
