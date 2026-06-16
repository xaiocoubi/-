package com.example.userapi.service;

import com.example.userapi.common.ApiResponse;
import com.example.userapi.dao.UserDao;
import com.example.userapi.dto.LoginRequest;
import com.example.userapi.dto.PasswordRequest;
import com.example.userapi.dto.RegisterRequest;
import com.example.userapi.model.UserAccount;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class UserService {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    private final UserDao userDao;
    private final TokenStore tokenStore;

    public UserService(UserDao userDao, TokenStore tokenStore) {
        this.userDao = userDao;
        this.tokenStore = tokenStore;
    }

    public ApiResponse<?> register(RegisterRequest request) {
        if (request.username() == null || request.username().isBlank()) {
            return ApiResponse.error(40001, "用户名不能为空");
        }

        if (request.password() == null || request.password().isBlank()) {
            return ApiResponse.error(40001, "密码不能为空");
        }

        if (request.phone() == null || !PHONE_PATTERN.matcher(request.phone()).matches()) {
            return ApiResponse.error(40001, "手机号格式错误");
        }

        if (userDao.countByUsername(request.username()) > 0) {
            return ApiResponse.error(40002, "用户名已存在");
        }

        userDao.insertUser(request);

        UserAccount user = userDao.findByUsername(request.username()).orElseThrow();

        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.id());
        data.put("username", user.username());

        return ApiResponse.success(data);
    }

    public ApiResponse<?> login(LoginRequest request) {
        if (request.username() == null || request.username().isBlank()) {
            return ApiResponse.error(40001, "用户名不能为空");
        }

        if (request.password() == null || request.password().isBlank()) {
            return ApiResponse.error(40001, "密码不能为空");
        }

        Optional<UserAccount> optionalUser = userDao.findByUsername(request.username());

        if (optionalUser.isEmpty()) {
            return ApiResponse.error(40003, "用户不存在");
        }

        UserAccount user = optionalUser.get();

        if (user.status() != 1) {
            return ApiResponse.error(40001, "账号状态异常");
        }

        if (!user.password().equals(request.password())) {
            return ApiResponse.error(40004, "密码错误");
        }

        String token = tokenStore.createToken(user.id());

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userId", user.id());

        return ApiResponse.success(data);
    }

    public ApiResponse<?> getUserInfo(String authorization) {
        Optional<Long> optionalUserId = tokenStore.getUserId(authorization);

        if (optionalUserId.isEmpty()) {
            return ApiResponse.error(40005, "token缺失或无效");
        }

        Optional<UserAccount> optionalUser = userDao.findById(optionalUserId.get());

        if (optionalUser.isEmpty()) {
            return ApiResponse.error(40003, "用户不存在");
        }

        UserAccount user = optionalUser.get();

        Map<String, Object> data = new HashMap<>();
        data.put("id", user.id());
        data.put("username", user.username());
        data.put("phone", user.phone());
        data.put("email", user.email());
        data.put("status", user.status());

        return ApiResponse.success(data);
    }

    public ApiResponse<?> updatePassword(String authorization, PasswordRequest request) {
        Optional<Long> optionalUserId = tokenStore.getUserId(authorization);

        if (optionalUserId.isEmpty()) {
            return ApiResponse.error(40005, "token缺失或无效");
        }

        if (request.oldPassword() == null || request.oldPassword().isBlank()) {
            return ApiResponse.error(40001, "原密码不能为空");
        }

        if (request.newPassword() == null || request.newPassword().isBlank()) {
            return ApiResponse.error(40001, "新密码不能为空");
        }

        if (request.oldPassword().equals(request.newPassword())) {
            return ApiResponse.error(40001, "新旧密码不能相同");
        }

        UserAccount user = userDao.findById(optionalUserId.get()).orElseThrow();

        if (!user.password().equals(request.oldPassword())) {
            return ApiResponse.error(40006, "原密码错误");
        }

        userDao.updatePassword(user.id(), request.newPassword());

        return ApiResponse.success();
    }
}