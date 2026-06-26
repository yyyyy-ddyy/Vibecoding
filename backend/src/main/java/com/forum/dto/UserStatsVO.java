package com.forum.dto;

import com.forum.entity.User;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserStatsVO {
    private Long userId;
    private Integer postCount;
    private Long totalLikesReceived;
    private Long totalViews;
    private Long totalComments;
    private Integer followerCount;
    private Integer followingCount;

    public static UserStatsVO of(User user, long totalLikes, long totalViews, long totalComments) {
        UserStatsVO vo = new UserStatsVO();
        vo.setUserId(user.getId());
        vo.setPostCount(user.getPostCount());
        vo.setTotalLikesReceived(totalLikes);
        vo.setTotalViews(totalViews);
        vo.setTotalComments(totalComments);
        vo.setFollowerCount(user.getFollowerCount());
        vo.setFollowingCount(user.getFollowingCount());
        return vo;
    }
}
