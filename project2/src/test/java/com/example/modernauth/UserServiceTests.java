package com.example.modernauth;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.modernauth.service.RegistrationRequest;
import com.example.modernauth.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class UserServiceTests {

    @Autowired
    private UserService userService;

    @Test
    void registeringDuplicateUsernameThrowsError() {
        RegistrationRequest request = new RegistrationRequest();
        request.setName("Test User");
        request.setUsername("test@example.com");
        request.setPassword("password123");

        userService.registerLocalUser(request);
        assertThrows(IllegalArgumentException.class, () -> userService.registerLocalUser(request));
    }
}
