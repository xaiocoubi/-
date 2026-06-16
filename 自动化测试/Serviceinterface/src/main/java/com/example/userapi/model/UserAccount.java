package com.example.userapi.model;

import java.time.LocalDateTime;

public record UserAccount(
        Long id,
        String username,
        String password,
        String phone,
        String email,
        Integer status,
        LocalDateTime createTime,
        LocalDateTime updateTime
) {
}