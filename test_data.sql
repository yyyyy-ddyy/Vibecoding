-- 创建测试用户
INSERT INTO users (username, password, nickname, status, post_count, follower_count, following_count, created_at, updated_at)
VALUES ('testuser', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '测试用户', 1, 0, 0, 0, NOW(), NOW());

-- 查看用户
SELECT id, username, nickname FROM users;

-- 插入点赞记录（testuser 点赞 dream 的帖子）
INSERT INTO post_likes (post_id, user_id, created_at)
VALUES (2, 2, NOW());

-- 更新帖子点赞数
UPDATE posts SET like_count = 1 WHERE id = 2;

-- 验证
SELECT pl.id, pl.post_id, pl.user_id, u.username
FROM post_likes pl
JOIN users u ON pl.user_id = u.id;
