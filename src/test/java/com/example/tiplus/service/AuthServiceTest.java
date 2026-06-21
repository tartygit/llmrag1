package com.example.tiplus.service;

import com.example.tiplus.model.User;
import com.example.tiplus.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    public void setup() {
        userRepository.deleteAll();
        User user = new User();
        user.setUsername("admin");
        user.setPassword(passwordEncoder.encode("secret"));
        userRepository.save(user);
    }

    @Test
    public void testValidCredentials() {
        assertTrue(authService.validateCredentials("admin", "secret"));
    }

    @Test
    public void testInvalidCredentials() {
        assertFalse(authService.validateCredentials("admin", "wrong"));
        assertFalse(authService.validateCredentials("unknown", "secret"));
    }
}
