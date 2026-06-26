package com.forum.dto;

import com.forum.entity.Post;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 首页热门帖子 VO（精简版，不含完整正文）
 */
@Data
public class HotPostVO {

    private Long id;
    private String title;
    private String summary;
    private String category;
    private String tags;
    private String coverImage;

    private Long userId;
    private String authorName;
    private String authorAvatar;

    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private Integer collectCount;
    private Double hotScore;

    private Boolean isTop;
    private Boolean isEssence;

    /** 当前用户是否已点赞 */
    private Boolean liked;

    private LocalDateTime createdAt;

    public static HotPostVO from(Post post) {
        HotPostVO vo = new HotPostVO();
        vo.setId(post.getId());
        vo.setTitle(post.getTitle());
        vo.setSummary(post.getSummary() != null ? post.getSummary()
                : (post.getContent().length() > 150 ? post.getContent().substring(0, 150) + "..." : post.getContent()));
        vo.setCategory(post.getCategory());
        vo.setTags(post.getTags());
        vo.setCoverImage(post.getCoverImage());
        vo.setUserId(post.getUserId());
        vo.setAuthorName(post.getAuthorName());
        vo.setAuthorAvatar(post.getAuthorAvatar());
        vo.setViewCount(post.getViewCount());
        vo.setLikeCount(post.getLikeCount());
        vo.setCommentCount(post.getCommentCount());
        vo.setCollectCount(post.getCollectCount());
        vo.setHotScore(post.getHotScore());
        vo.setIsTop(post.getIsTop());
        vo.setIsEssence(post.getIsEssence());
        vo.setLiked(false); // 默认未点赞，后续由 Service 层填充
        vo.setCreatedAt(post.getCreatedAt());
        return vo;
    }
}
