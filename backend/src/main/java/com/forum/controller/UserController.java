package com.forum.controller;

import com.forum.common.Result;
import com.forum.dto.UpdateProfileRequest;
import com.forum.dto.UserStatsVO;
import com.forum.dto.UserVO;
import com.forum.service.UserService;
import com.forum.utils.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 根据 ID 获取用户公开信息
     */
    @GetMapping("/{id}")
    public Result<UserVO> getUser(@PathVariable Long id) {
        return Result.success(userService.getUserById(id));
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
     * 更新当前用户资料
     */
    @PutMapping("/me")
    public Result<UserVO> updateProfile(@Valid @RequestBody UpdateProfileRequest req) {
        Long userId = SecurityUtil.getCurrentUserId();
        return Result.success("资料更新成功", userService.updateProfile(userId, req));
    }

    /**
     * 获取用户统计数据
     */
    @GetMapping("/{id}/stats")
    public Result<UserStatsVO> getUserStats(@PathVariable Long id) {
        return Result.success(userService.getUserStats(id));
    }
}
