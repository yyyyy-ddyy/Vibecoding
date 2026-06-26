-- ============================================
-- 论坛系统数据库初始化脚本
-- ============================================

CREATE DATABASE IF NOT EXISTS `forum_db`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE `forum_db`;

-- 用户表
CREATE TABLE IF NOT EXISTS `users` (
    `id`              BIGINT          NOT NULL AUTO_INCREMENT,
    `username`        VARCHAR(50)     NOT NULL COMMENT '用户名',
    `password`        VARCHAR(100)    NOT NULL COMMENT '密码（BCrypt加密）',
    `nickname`        VARCHAR(50)     DEFAULT NULL COMMENT '昵称',
    `email`           VARCHAR(100)    DEFAULT NULL COMMENT '邮箱',
    `avatar`          VARCHAR(255)    DEFAULT NULL COMMENT '头像URL',
    `bio`             TEXT            COMMENT '个人简介',
    `post_count`      INT             NOT NULL DEFAULT 0 COMMENT '发帖数',
    `follower_count`  INT             NOT NULL DEFAULT 0 COMMENT '粉丝数',
    `following_count` INT             NOT NULL DEFAULT 0 COMMENT '关注数',
    `status`          INT             NOT NULL DEFAULT 1 COMMENT '1正常 0禁用',
    `created_at`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 帖子表
CREATE TABLE IF NOT EXISTS `posts` (
    `id`                BIGINT        NOT NULL AUTO_INCREMENT,
    `title`             VARCHAR(100)  NOT NULL COMMENT '标题',
    `content`           TEXT          NOT NULL COMMENT '正文',
    `summary`           VARCHAR(500)  DEFAULT NULL COMMENT '摘要',
    `category`          VARCHAR(50)   DEFAULT NULL COMMENT '分类',
    `tags`              VARCHAR(500)  DEFAULT NULL COMMENT '标签，逗号分隔',
    `cover_image`       VARCHAR(500)  DEFAULT NULL COMMENT '封面图',
    `user_id`           BIGINT        NOT NULL COMMENT '作者ID',
    `author_name`       VARCHAR(50)   DEFAULT NULL COMMENT '作者名（冗余）',
    `author_avatar`     VARCHAR(255)  DEFAULT NULL COMMENT '作者头像（冗余）',
    `status`            INT           NOT NULL DEFAULT 0 COMMENT '0审核中 1已发布 2已拒绝 3已下架',
    `moderation_reason` VARCHAR(500)  DEFAULT NULL COMMENT '审核说明',
    `view_count`        INT           NOT NULL DEFAULT 0 COMMENT '浏览数',
    `like_count`        INT           NOT NULL DEFAULT 0 COMMENT '点赞数',
    `comment_count`     INT           NOT NULL DEFAULT 0 COMMENT '评论数',
    `collect_count`     INT           NOT NULL DEFAULT 0 COMMENT '收藏数',
    `hot_score`         DOUBLE        NOT NULL DEFAULT 0 COMMENT '热度分',
    `is_top`            TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '是否置顶',
    `is_essence`        TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '是否精华',
    `created_at`        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_status_created` (`status`, `created_at`),
    KEY `idx_hot_score` (`hot_score`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子表';
