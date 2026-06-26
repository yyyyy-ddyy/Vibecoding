package com.forum.repository;

import com.forum.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    /**
     * 查询已发布的热门帖子（按热度分降序）
     */
    @Query("SELECT p FROM Post p WHERE p.status = 1 ORDER BY p.isTop DESC, p.hotScore DESC, p.createdAt DESC")
    Page<Post> findHotPosts(Pageable pageable);

    /**
     * 查询最新帖子
     */
    Page<Post> findByStatusOrderByCreatedAtDesc(Integer status, Pageable pageable);

    /**
     * 用户的帖子
     */
    Page<Post> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, Integer status, Pageable pageable);

    /**
     * 累加浏览数
     */
    @Modifying
    @Query("UPDATE Post p SET p.viewCount = p.viewCount + 1 WHERE p.id = :id")
    void incrementViewCount(@Param("id") Long id);

    /**
     * 累加点赞数
     */
    @Modifying
    @Query("UPDATE Post p SET p.likeCount = p.likeCount + 1 WHERE p.id = :id")
    void incrementLikeCount(@Param("id") Long id);

    /**
     * 减少点赞数（不低于0）
     */
    @Modifying
    @Query("UPDATE Post p SET p.likeCount = GREATEST(p.likeCount - 1, 0) WHERE p.id = :id")
    void decrementLikeCount(@Param("id") Long id);

    /**
     * 更新热度分
     */
    @Modifying
    @Query("UPDATE Post p SET p.hotScore = :score WHERE p.id = :id")
    void updateHotScore(@Param("id") Long id, @Param("score") Double score);

    /**
     * 统计用户帖子数
     */
    long countByUserIdAndStatus(Long userId, Integer status);

    /**
     * 统计用户已发布帖子的总获赞数
     */
    @Query("SELECT COALESCE(SUM(p.likeCount), 0) FROM Post p WHERE p.userId = :userId AND p.status = 1")
    long sumLikeCountByUserId(@Param("userId") Long userId);

    /**
     * 统计用户已发布帖子的总浏览数
     */
    @Query("SELECT COALESCE(SUM(p.viewCount), 0) FROM Post p WHERE p.userId = :userId AND p.status = 1")
    long sumViewCountByUserId(@Param("userId") Long userId);

    /**
     * 统计用户已发布帖子的总评论数
     */
    @Query("SELECT COALESCE(SUM(p.commentCount), 0) FROM Post p WHERE p.userId = :userId AND p.status = 1")
    long sumCommentCountByUserId(@Param("userId") Long userId);

    /**
     * 根据分类查询
     */
    @Query("SELECT p FROM Post p WHERE (p.category = :category OR p.category IS NULL) AND p.status = :status ORDER BY p.hotScore DESC")
    Page<Post> findByCategoryAndStatusOrderByHotScoreDesc(@Param("category") String category, @Param("status") Integer status, Pageable pageable);

    /**
     * 带悲观锁查询帖子（用于点赞等并发操作）
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Post p WHERE p.id = :id")
    Optional<Post> findByIdWithLock(@Param("id") Long id);

    /**
     * 统计最近N天发布的帖子
     */
    long countByStatusAndCreatedAtAfter(Integer status, LocalDateTime after);
}
