package com.forum.service;

import com.forum.common.BusinessException;
import com.forum.dto.*;
import com.forum.entity.Post;
import com.forum.entity.PostLike;
import com.forum.entity.User;
import com.forum.repository.PostLikeRepository;
import com.forum.repository.PostRepository;
import com.forum.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final PostLikeRepository postLikeRepository;
    private final AiModerationService aiModerationService;

    /** 状态：审核中 */
    private static final int STATUS_PENDING = 0;
    /** 状态：已发布 */
    private static final int STATUS_PUBLISHED = 1;
    /** 状态：审核拒绝 */
    private static final int STATUS_REJECTED = 2;
    /** 状态：已下架 */
    private static final int STATUS_OFFLINE = 3;

    /**
     * 发帖（带 AI 审核）
     */
    @Transactional
    public Map<String, Object> createPost(Long userId, CreatePostRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));

        // AI 审核
        ModerationResult result = aiModerationService.moderate(request.getTitle(), request.getContent());
        log.info("AI moderation for post by user={}, approved={}, reason={}",
                userId, result.isApproved(), result.getReason());

        Post post = new Post();
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setSummary(request.getSummary() != null ? request.getSummary()
                : (request.getContent().length() > 150
                        ? request.getContent().substring(0, 150) + "..."
                        : request.getContent()));
        post.setCategory(request.getCategory());
        post.setTags(request.getTags());
        post.setCoverImage(request.getCoverImage());
        post.setUserId(userId);
        post.setAuthorName(user.getNickname() != null ? user.getNickname() : user.getUsername());
        post.setAuthorAvatar(user.getAvatar());

        if (result.isApproved()) {
            post.setStatus(STATUS_PUBLISHED);
            post.setHotScore(calcInitialHotScore());
            // 累加用户发帖数
            user.setPostCount(user.getPostCount() + 1);
            userRepository.save(user);
        } else if (result.isNeedReview()) {
            post.setStatus(STATUS_PENDING);
        } else {
            post.setStatus(STATUS_REJECTED);
        }
        post.setModerationReason(result.getReason());
        post = postRepository.save(post);

        Map<String, Object> resp = new HashMap<>();
        resp.put("post", PostVO.from(post));
        resp.put("moderation", result);

        if (post.getStatus() == STATUS_PUBLISHED) {
            resp.put("message", "发布成功");
        } else if (post.getStatus() == STATUS_REJECTED) {
            resp.put("message", "内容未通过审核：" + result.getReason());
        } else {
            resp.put("message", "内容已提交，等待人工复审");
        }
        return resp;
    }

    /**
     * 首页热门帖子（公开）
     */
    public Map<String, Object> listHotPosts(int page, int size, Long currentUserId) {
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), Math.min(50, Math.max(1, size)));
        Page<Post> pageData = postRepository.findHotPosts(pageable);

        Map<String, Object> resp = new HashMap<>();
        List<HotPostVO> list = pageData.getContent().stream().map(HotPostVO::from).collect(Collectors.toList());
        fillLiked(list, currentUserId);
        resp.put("list", list);
        resp.put("total", pageData.getTotalElements());
        resp.put("page", page);
        resp.put("size", size);
        resp.put("totalPages", pageData.getTotalPages());
        return resp;
    }

    /**
     * 最新帖子
     */
    public Map<String, Object> listLatest(int page, int size, Long currentUserId) {
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), Math.min(50, Math.max(1, size)));
        Page<Post> pageData = postRepository.findByStatusOrderByCreatedAtDesc(STATUS_PUBLISHED, pageable);
        Map<String, Object> resp = new HashMap<>();
        List<HotPostVO> list = pageData.getContent().stream().map(HotPostVO::from).collect(Collectors.toList());
        fillLiked(list, currentUserId);
        resp.put("list", list);
        resp.put("total", pageData.getTotalElements());
        resp.put("page", page);
        resp.put("size", size);
        resp.put("totalPages", pageData.getTotalPages());
        return resp;
    }

    /**
     * 按分类查询
     */
    public Map<String, Object> listByCategory(String category, int page, int size, Long currentUserId) {
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), Math.min(50, Math.max(1, size)));
        Page<Post> pageData = postRepository.findByCategoryAndStatusOrderByHotScoreDesc(
                category, STATUS_PUBLISHED, pageable);
        Map<String, Object> resp = new HashMap<>();
        List<HotPostVO> list = pageData.getContent().stream().map(HotPostVO::from).collect(Collectors.toList());
        fillLiked(list, currentUserId);
        resp.put("list", list);
        resp.put("total", pageData.getTotalElements());
        resp.put("page", page);
        resp.put("size", size);
        resp.put("totalPages", pageData.getTotalPages());
        return resp;
    }

    /**
     * 查询某用户的帖子（公开）
     */
    public Map<String, Object> listByUser(Long userId, int page, int size, Long currentUserId) {
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), Math.min(50, Math.max(1, size)));
        Page<Post> pageData = postRepository.findByUserIdAndStatusOrderByCreatedAtDesc(
                userId, STATUS_PUBLISHED, pageable);
        Map<String, Object> resp = new HashMap<>();
        List<HotPostVO> list = pageData.getContent().stream().map(HotPostVO::from).collect(Collectors.toList());
        fillLiked(list, currentUserId);
        resp.put("list", list);
        resp.put("total", pageData.getTotalElements());
        resp.put("page", page);
        resp.put("size", size);
        resp.put("totalPages", pageData.getTotalPages());
        return resp;
    }

    /**
     * 帖子详情
     */
    @Transactional
    public PostVO getDetail(Long id, Long currentUserId) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "帖子不存在"));
        if (post.getStatus() == STATUS_REJECTED || post.getStatus() == STATUS_OFFLINE) {
            throw new BusinessException(403, "帖子不可访问");
        }
        postRepository.incrementViewCount(id);
        post.setViewCount(post.getViewCount() + 1);
        PostVO vo = PostVO.from(post);
        if (currentUserId != null) {
            vo.setLiked(postLikeRepository.existsByPostIdAndUserId(id, currentUserId));
        }
        return vo;
    }

    /**
     * 点赞 / 取消点赞（toggle）- 优化版：使用增量更新
     */
    @Transactional
    public Map<String, Object> toggleLike(Long postId, Long userId) {
        Post post = postRepository.findByIdWithLock(postId)
                .orElseThrow(() -> new BusinessException(404, "帖子不存在"));
        if (post.getStatus() != STATUS_PUBLISHED) {
            throw new BusinessException(403, "帖子不可操作");
        }
        if (post.getUserId().equals(userId)) {
            throw new BusinessException("不能给自己的帖子点赞");
        }

        boolean exists = postLikeRepository.existsByPostIdAndUserId(postId, userId);
        boolean likedNow;
        int newLikeCount;
        if (exists) {
            postLikeRepository.deleteByPostIdAndUserId(postId, userId);
            postRepository.decrementLikeCount(postId);
            newLikeCount = Math.max(0, post.getLikeCount() - 1);
            likedNow = false;
        } else {
            PostLike like = new PostLike();
            like.setPostId(postId);
            like.setUserId(userId);
            postLikeRepository.save(like);
            postRepository.incrementLikeCount(postId);
            newLikeCount = post.getLikeCount() + 1;
            likedNow = true;
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("liked", likedNow);
        resp.put("likeCount", newLikeCount);
        return resp;
    }

    /**
     * 批量填充 liked 字段
     */
    private void fillLiked(List<HotPostVO> list, Long currentUserId) {
        if (currentUserId == null || list.isEmpty()) return;
        List<Long> postIds = list.stream().map(HotPostVO::getId).collect(Collectors.toList());
        List<Long> likedIds = postLikeRepository.findLikedPostIds(currentUserId, postIds);
        if (likedIds == null) likedIds = Collections.emptyList();
        Set<Long> likedSet = new HashSet<>(likedIds);
        for (HotPostVO vo : list) {
            vo.setLiked(likedSet.contains(vo.getId()));
        }
    }

    /**
     * 计算初始热度分（新发布给予初始权重）
     */
    private double calcInitialHotScore() {
        // 初始热度 = 100（保证能在首页出现一段时间）
        return 100.0;
    }

    /**
     * 热度算法：综合浏览、点赞、评论、收藏、时间衰减
     * 借鉴 Hacker News 公式：score = (P-1) / (T+2)^G
     */
    public double calcHotScore(Post post) {
        long ageHours = ChronoUnit.HOURS.between(post.getCreatedAt(), LocalDateTime.now());
        double weight = post.getLikeCount() * 3.0
                + post.getCommentCount() * 5.0
                + post.getCollectCount() * 4.0
                + post.getViewCount() * 0.5;
        if (post.getIsTop()) weight += 1000;
        if (post.getIsEssence()) weight += 500;
        double gravity = 1.5;
        double score = (weight + 1) / Math.pow(ageHours + 2, gravity);
        return Math.round(score * 1000.0) / 1000.0;
    }
}
