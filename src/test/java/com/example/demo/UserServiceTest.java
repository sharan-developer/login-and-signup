
package com.example.demo;

import com.example.demo.dto.SignInRequest;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.UserService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private UserRepository repository;
    private UserService service;

    @BeforeEach
    void setup() {
        repository = mock(UserRepository.class);
        service = new UserService(repository);
    }

    // Test 1: Successful signup
    @Test
    void testSignupSuccess() {

        SignInRequest request = new SignInRequest();
        request.setUsername("rahul");
        request.setPassword("Rahul@123");

        when(repository.existsByUsername("rahul"))
                .thenReturn(false);

        when(repository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User user = invocation.getArgument(0);
                    user.id = 1L;
                    return user;
                });

        User result = service.createUser(request);

        assertEquals("rahul", result.username);
        assertNotNull(result.id);

        assertNotEquals("Rahul@123", result.password);

        assertTrue(new BCryptPasswordEncoder()
                .matches("Rahul@123", result.password));

        verify(repository).save(any(User.class));
    }

    // Test 2: Duplicate username
    @Test
    void testDuplicateSignup() {

        SignInRequest request = new SignInRequest();
        request.setUsername("rahul");
        request.setPassword("Rahul@123");

        when(repository.existsByUsername("rahul"))
                .thenReturn(true);

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> service.createUser(request));

        assertEquals(409, exception.getStatusCode().value());

        verify(repository, never()).save(any(User.class));
    }

    // Test 3: Successful signin
    @Test
    void testSigninSuccess() {

        User user = new User();
        user.id = 1L;
        user.username = "rahul";
        user.password = new BCryptPasswordEncoder()
                .encode("Rahul@123");

        when(repository.findByUsername("rahul"))
                .thenReturn(Optional.of(user));

        SignInRequest request = new SignInRequest();
        request.setUsername("rahul");
        request.setPassword("Rahul@123");

        User result = service.signIn(request);

        assertEquals("rahul", result.username);
        assertEquals(1L, result.id.longValue());
    }

    // Test 4: Incorrect password
    @Test
    void testWrongPassword() {

        User user = new User();
        user.username = "rahul";
        user.password = new BCryptPasswordEncoder()
                .encode("Rahul@123");

        when(repository.findByUsername("rahul"))
                .thenReturn(Optional.of(user));

        SignInRequest request = new SignInRequest();
        request.setUsername("rahul");
        request.setPassword("Wrong@123");

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> service.signIn(request));

        assertEquals(401, exception.getStatusCode().value());
    }

    // Test 5: User not found
    @Test
    void testUserNotFound() {

        when(repository.findByUsername("unknown"))
                .thenReturn(Optional.empty());

        SignInRequest request = new SignInRequest();
        request.setUsername("unknown");
        request.setPassword("Unknown@123");

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> service.signIn(request));

        assertEquals(401, exception.getStatusCode().value());
    }
}
