package com.forum.dto;

import com.forum.entity.Post;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PostVO {

    private Long id;
    private String title;
    private String content;
    private String summary;
    private String category;
    private String tags;
    private String coverImage;

    private Long userId;
    private String authorName;
    private String authorAvatar;

    private Integer status;
    private String moderationReason;

    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private Integer collectCount;
    private Double hotScore;

    private Boolean isTop;
    private Boolean isEssence;

    /** 当前用户是否已点赞 */
    private Boolean liked;

    /** 当前用户是否已评论（预留） */
    private Boolean commented;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static PostVO from(Post post) {
        PostVO vo = new PostVO();
        vo.setId(post.getId());
        vo.setTitle(post.getTitle());
        vo.setContent(post.getContent());
        vo.setSummary(post.getSummary());
        vo.setCategory(post.getCategory());
        vo.setTags(post.getTags());
        vo.setCoverImage(post.getCoverImage());
        vo.setUserId(post.getUserId());
        vo.setAuthorName(post.getAuthorName());
        vo.setAuthorAvatar(post.getAuthorAvatar());
        vo.setStatus(post.getStatus());
        vo.setModerationReason(post.getModerationReason());
        vo.setViewCount(post.getViewCount());
        vo.setLikeCount(post.getLikeCount());
        vo.setCommentCount(post.getCommentCount());
        vo.setCollectCount(post.getCollectCount());
        vo.setHotScore(post.getHotScore());
        vo.setIsTop(post.getIsTop());
        vo.setIsEssence(post.getIsEssence());
        vo.setLiked(false); // 默认未点赞，后续由 Service 层填充
        vo.setCommented(false);
        vo.setCreatedAt(post.getCreatedAt());
        vo.setUpdatedAt(post.getUpdatedAt());
        return vo;
    }
}
