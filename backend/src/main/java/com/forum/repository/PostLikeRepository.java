package com.forum.repository;

import com.forum.entity.PostLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostLikeRepository extends JpaRepository<PostLike, Long> {

    /**
     * 判断用户是否已点赞某帖子
     */
    boolean existsByPostIdAndUserId(Long postId, Long userId);

    /**
     * 删除点赞记录
     */
    void deleteByPostIdAndUserId(Long postId, Long userId);

    /**
     * 批量查询用户点赞过的帖子 ID
     */
    @Query("SELECT pl.postId FROM PostLike pl WHERE pl.userId = :userId AND pl.postId IN :postIds")
    List<Long> findLikedPostIds(@Param("userId") Long userId, @Param("postIds") List<Long> postIds);
}
