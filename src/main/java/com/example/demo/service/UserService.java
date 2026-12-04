package com.example.demo.service;

import com.example.demo.dto.SignInRequest;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.nio.charset.StandardCharsets;

@Service
public class UserService {

    private final UserRepository repository;

    private final BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder();

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    // SIGN UP
    public User createUser(SignInRequest request) {

        if (repository.existsByUsername(request.getUsername())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists");
        }

        if (request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password is too long");
        }

        User user = new User();

        user.username = request.getUsername();
        user.password = encoder.encode(request.getPassword());
        user.createdAt = LocalDateTime.now();

        return repository.save(user);
    }

    // SIGN IN
    public User signIn(SignInRequest request) {

        User user = repository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid username or password"));

        if (request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72
                || !encoder.matches(request.getPassword(), user.password)) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid username or password");
        }

        return user;
    }
}