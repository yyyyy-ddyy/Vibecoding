package com.forum.controller;

import com.forum.common.Result;
import com.forum.dto.CreatePostRequest;
import com.forum.dto.PostVO;
import com.forum.service.PostService;
import com.forum.utils.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    /**
     * 发帖（需登录，会经过 AI 审核）
     */
    @PostMapping
    public Result<Map<String, Object>> createPost(@Valid @RequestBody CreatePostRequest request) {
        Long userId = SecurityUtil.getCurrentUserId();
        return Result.success(postService.createPost(userId, request));
    }

    /**
     * 首页热门帖子（公开）
     */
    @GetMapping("/hot")
    public Result<Map<String, Object>> hotPosts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = currentUserIdOrNull();
        return Result.success(postService.listHotPosts(page, size, userId));
    }

    /**
     * 最新帖子（公开）
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> latest(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = currentUserIdOrNull();
        return Result.success(postService.listLatest(page, size, userId));
    }

    /**
     * 按分类查询帖子（公开）
     */
    @GetMapping("/category/{category}")
    public Result<Map<String, Object>> byCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = currentUserIdOrNull();
        return Result.success(postService.listByCategory(category, page, size, userId));
    }

    /**
     * 查询某用户的帖子（公开）
     */
    @GetMapping("/user/{userId}")
    public Result<Map<String, Object>> byUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long current = currentUserIdOrNull();
        return Result.success(postService.listByUser(userId, page, size, current));
    }

    /**
     * 帖子详情（公开）
     */
    @GetMapping("/{id}")
    public Result<PostVO> detail(@PathVariable Long id) {
        Long userId = currentUserIdOrNull();
        return Result.success(postService.getDetail(id, userId));
    }

    /**
     * 点赞 / 取消点赞（需登录）
     */
    @PostMapping("/{id}/like")
    public Result<Map<String, Object>> like(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserId();
        return Result.success(postService.toggleLike(id, userId));
    }

    /**
     * 获取当前用户 ID（允许匿名）
     */
    private Long currentUserIdOrNull() {
        try {
            return SecurityUtil.getCurrentUserId();
        } catch (Exception e) {
            return null;
        }
    }
}
