package com.time.usermanagement.config;

import com.time.usermanagement.dto.UserRequestDto;
import com.time.usermanagement.model.UserRole;
import com.time.usermanagement.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final boolean seedEnabled;

    public DataInitializer(
            UserService userService,
            @Value("${app.seed-data.enabled:true}") boolean seedEnabled) {
        this.userService = userService;
        this.seedEnabled = seedEnabled;
    }

    @Override
    public void run(String... args) {
        if (!seedEnabled || !userService.isEmpty()) {
            return;
        }
        userService.createUser(new UserRequestDto(
                "Aarav Sharma", "aarav.sharma@example.com", "+91-9876543210", UserRole.ADMIN, true));
        userService.createUser(new UserRequestDto(
                "Diya Nair", "diya.nair@example.com", "+91-9876501234", UserRole.MODERATOR, true));
        userService.createUser(new UserRequestDto(
                "Rohan Verma", "rohan.verma@example.com", "+91-9123456780", UserRole.USER, true));
    }
}
