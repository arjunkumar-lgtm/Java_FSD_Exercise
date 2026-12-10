package com.time.usermanagement;

import com.time.usermanagement.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class UserManagementApplicationTests {

    @Autowired
    private UserService userService;

    @Test
    void contextLoadsAndSeedsSampleUsers() {
        assertThat(userService.getAllUsers()).hasSizeGreaterThanOrEqualTo(3);
    }
}
