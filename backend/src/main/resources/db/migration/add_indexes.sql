-- 为 post_likes 表添加复合索引，优化点赞相关查询
CREATE INDEX idx_post_likes_post_user ON post_likes(post_id, user_id);
CREATE INDEX idx_post_likes_user_post ON post_likes(user_id, post_id);
