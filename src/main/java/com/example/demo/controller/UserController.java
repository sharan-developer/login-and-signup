package com.example.demo.controller;

import com.example.demo.dto.SignInRequest;
import com.example.demo.dto.SignInResponse;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;

@RestController
@Tag(name = "Authentication API",
        description = "User registration and login APIs")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    // SIGN UP
    @Operation(
            summary = "Register a new user",
            description = "Creates a new account and stores the hashed password"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content),
            @ApiResponse(responseCode = "409", description = "Username already exists", content = @Content)
    })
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
    @Operation(
            summary = "Login existing user",
            description = "Verifies username and password"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content),
            @ApiResponse(responseCode = "401", description = "Invalid username or password", content = @Content)
    })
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