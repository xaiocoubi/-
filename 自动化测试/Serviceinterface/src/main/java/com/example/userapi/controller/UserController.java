package com.example.userapi.controller;

import com.example.userapi.common.ApiResponse;
import com.example.userapi.dto.LoginRequest;
import com.example.userapi.dto.PasswordRequest;
import com.example.userapi.dto.RegisterRequest;
import com.example.userapi.service.UserService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ApiResponse<?> register(@RequestBody RegisterRequest request) {
        return userService.register(request);
    }

    @PostMapping("/login")
    public ApiResponse<?> login(@RequestBody LoginRequest request) {
        return userService.login(request);
    }

    @GetMapping("/info")
    public ApiResponse<?> getUserInfo(
            @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        return userService.getUserInfo(authorization);
    }

    @PutMapping("/password")
    public ApiResponse<?> updatePassword(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody PasswordRequest request
    ) {
        return userService.updatePassword(authorization, request);
    }
}