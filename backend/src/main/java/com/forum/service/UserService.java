package com.forum.service;

import com.forum.common.BusinessException;
import com.forum.dto.LoginRequest;
import com.forum.dto.LoginResponse;
import com.forum.dto.RegisterRequest;
import com.forum.dto.UpdateProfileRequest;
import com.forum.dto.UserStatsVO;
import com.forum.dto.UserVO;
import com.forum.entity.User;
import com.forum.repository.PostRepository;
import com.forum.repository.UserRepository;
import com.forum.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /**
     * 用户注册
     */
    @Transactional
    public LoginResponse register(RegisterRequest request) {
        // 校验用户名是否已存在
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("该用户名已被使用");
        }

        // 校验邮箱
        if (request.getEmail() != null && !request.getEmail().isEmpty()
                && userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("该邮箱已被注册");
        }

        // 创建用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname() != null ? request.getNickname() : request.getUsername());
        user.setEmail(request.getEmail());
        user.setAvatar("/api/avatar/svg?seed=" + request.getUsername() + "&size=200");
        user.setStatus(1);
        user.setPostCount(0);
        user.setFollowerCount(0);
        user.setFollowingCount(0);

        user = userRepository.save(user);
        log.info("User registered successfully: {}", user.getUsername());

        // 生成 token 并返回
        return buildLoginResponse(user);
    }

    /**
     * 用户登录
     */
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException(401, "用户名或密码错误"));

        if (user.getStatus() == 0) {
            throw new BusinessException(403, "账号已被禁用");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        log.info("User logged in: {}", user.getUsername());
        return buildLoginResponse(user);
    }

    /**
     * 根据ID获取用户信息
     */
    public UserVO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));
        UserVO vo = UserVO.from(user);
        // 填充统计字段
        vo.setTotalLikesReceived(postRepository.sumLikeCountByUserId(id));
        vo.setTotalViews(postRepository.sumViewCountByUserId(id));
        vo.setTotalComments(postRepository.sumCommentCountByUserId(id));
        return vo;
    }

    /**
     * 获取当前登录用户信息
     */
    public UserVO getCurrentUser(Long userId) {
        return getUserById(userId);
    }

    /**
     * 获取用户统计数据
     */
    public UserStatsVO getUserStats(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));
        long likes = postRepository.sumLikeCountByUserId(userId);
        long views = postRepository.sumViewCountByUserId(userId);
        long comments = postRepository.sumCommentCountByUserId(userId);
        return UserStatsVO.of(user, likes, views, comments);
    }

    /**
     * 更新个人资料
     */
    @Transactional
    public UserVO updateProfile(Long userId, UpdateProfileRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));

        if (req.getNickname() != null && !req.getNickname().isEmpty()) {
            user.setNickname(req.getNickname().trim());
        }
        if (req.getEmail() != null && !req.getEmail().isEmpty()) {
            // 校验邮箱唯一性
            if (userRepository.existsByEmail(req.getEmail())
                    && !req.getEmail().equals(user.getEmail())) {
                throw new BusinessException("该邮箱已被其他账号使用");
            }
            user.setEmail(req.getEmail().trim());
        }
        if (req.getAvatar() != null && !req.getAvatar().isEmpty()) {
            user.setAvatar(req.getAvatar().trim());
        }
        if (req.getBio() != null) {
            user.setBio(req.getBio());
        }

        user = userRepository.save(user);
        log.info("User profile updated: {}", user.getUsername());
        return getUserById(user.getId());
    }

    private LoginResponse buildLoginResponse(User user) {
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setTokenType("Bearer");
        response.setExpiresIn(jwtUtil.getExpiration());
        response.setUser(UserVO.from(user));
        return response;
    }
}
