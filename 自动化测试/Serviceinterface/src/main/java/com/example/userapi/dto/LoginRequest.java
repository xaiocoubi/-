package com.example.userapi.dto;

public record LoginRequest(
        String username,
        String password
) {
}