package com.forum.controller;

import com.forum.common.Result;
import com.forum.dto.LoginRequest;
import com.forum.dto.LoginResponse;
import com.forum.dto.RegisterRequest;
import com.forum.dto.UserVO;
import com.forum.service.UserService;
import com.forum.utils.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        return Result.success("注册成功", userService.register(request));
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success("登录成功", userService.login(request));
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/me")
    public Result<UserVO> me() {
        Long userId = SecurityUtil.getCurrentUserId();
        return Result.success(userService.getCurrentUser(userId));
    }

    /**
     * 用户登出（前端清除token即可，此处可扩展为token黑名单）
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success("退出成功", null);
    }
}
