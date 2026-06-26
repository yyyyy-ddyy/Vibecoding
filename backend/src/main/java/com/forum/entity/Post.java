package com.forum.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "posts", indexes = {
        @Index(name = "idx_status_created", columnList = "status, createdAt"),
        @Index(name = "idx_hot_score", columnList = "hotScore"),
        @Index(name = "idx_user_id", columnList = "userId")
})
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    /** 摘要（AI生成或截取） */
    @Column(length = 500)
    private String summary;

    @Column(length = 50)
    private String category;

    @Column(length = 500)
    private String tags;

    /** 封面图 */
    @Column(length = 500)
    private String coverImage;

    @Column(nullable = false)
    private Long userId;

    /** 作者名（冗余存储，便于查询） */
    @Column(length = 50)
    private String authorName;

    @Column(length = 255)
    private String authorAvatar;

    /** 状态：0-审核中 1-已发布 2-审核拒绝 3-已下架 */
    @Column(nullable = false)
    private Integer status = 0;

    /** 审核结果说明 */
    @Column(length = 500)
    private String moderationReason;

    /** 浏览数 */
    @Column(nullable = false)
    private Integer viewCount = 0;

    /** 点赞数 */
    @Column(nullable = false)
    private Integer likeCount = 0;

    /** 评论数 */
    @Column(nullable = false)
    private Integer commentCount = 0;

    /** 收藏数 */
    @Column(nullable = false)
    private Integer collectCount = 0;

    /** 热度分数（用于排序） */
    @Column(nullable = false)
    private Double hotScore = 0.0;

    /** 是否置顶 */
    @Column(nullable = false)
    private Boolean isTop = false;

    /** 是否精华 */
    @Column(nullable = false)
    private Boolean isEssence = false;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
