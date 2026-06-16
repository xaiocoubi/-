package com.example.userapi.dto;

public record RegisterRequest(
        String username,
        String password,
        String phone,
        String email
) {
}