package com.example.userapi.dto;

public record PasswordRequest(
        String oldPassword,
        String newPassword
) {
}