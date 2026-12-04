package com.example.demo.dto;

public class SignInResponse {

    public Long id;
    public String username;
    public String message;

    public SignInResponse(Long id, String username, String message) {
        this.id = id;
        this.username = username;
        this.message = message;
    }
}