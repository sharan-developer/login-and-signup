package com.example.demo.controller;

import com.example.demo.dto.SignInRequest;
import com.example.demo.dto.SignInResponse;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    // SIGN UP
    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public SignInResponse signUp(
            @Valid @RequestBody SignInRequest request) {

        User user = service.createUser(request);

        return new SignInResponse(
                user.id,
                user.username,
                "User created successfully"
        );
    }

    // SIGN IN
    @PostMapping("/signin")
    @ResponseStatus(HttpStatus.OK)
    public SignInResponse signIn(
            @Valid @RequestBody SignInRequest request) {

        User user = service.signIn(request);

        return new SignInResponse(
                user.id,
                user.username,
                "Login successful"
        );
    }
}