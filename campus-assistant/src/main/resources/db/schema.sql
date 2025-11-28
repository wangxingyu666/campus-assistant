-- ============================================
-- 智能校园助手数据库表结构
-- Database: campus_assistant
-- Version: 1.0
-- Date: 2024
-- ============================================

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS `campus_assistant` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `campus_assistant`;

-- ============================================
-- 1. 用户表 (user)
-- ============================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名（唯一）',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `dept` VARCHAR(100) DEFAULT NULL COMMENT '部门',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_phone` (`phone`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ============================================
-- 2. 账户绑定表 (account_bind)
-- ============================================
DROP TABLE IF EXISTS `account_bind`;
CREATE TABLE `account_bind` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '绑定ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `bind_type` VARCHAR(20) NOT NULL COMMENT '绑定类型：dingtalk, feishu, wechat',
    `external_id` VARCHAR(100) NOT NULL COMMENT '第三方平台用户ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_bind_type` (`bind_type`),
    UNIQUE KEY `uk_bind` (`bind_type`, `external_id`),
    CONSTRAINT `fk_account_bind_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='账户绑定表（第三方登录）';

-- ============================================
-- 3. 认证Token表 (auth_token)
-- ============================================
DROP TABLE IF EXISTS `auth_token`;
CREATE TABLE `auth_token` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Token ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `token` VARCHAR(500) NOT NULL COMMENT 'JWT Token',
    `expire_time` DATETIME NOT NULL COMMENT '过期时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_token` (`token`(255)),
    KEY `idx_expire_time` (`expire_time`),
    CONSTRAINT `fk_auth_token_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='认证Token表';

-- ============================================
-- 4. 短信验证码日志表 (sms_log)
-- ============================================
DROP TABLE IF EXISTS `sms_log`;
CREATE TABLE `sms_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
    `code` VARCHAR(10) NOT NULL COMMENT '验证码',
    `expire_time` DATETIME NOT NULL COMMENT '过期时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_phone` (`phone`),
    KEY `idx_expire_time` (`expire_time`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='短信验证码日志表';

-- ============================================
-- 5. 会话表 (session) - Day 3 使用
-- ============================================
DROP TABLE IF EXISTS `session`;
CREATE TABLE `session` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '会话ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `name` VARCHAR(100) DEFAULT NULL COMMENT '会话名称',
    `pinned` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否置顶：0-否，1-是',
    `archived` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否归档：0-否，1-是',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_updated_at` (`updated_at`),
    CONSTRAINT `fk_session_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会话表';

-- ============================================
-- 6. 消息表 (message) - Day 4 使用
-- ============================================
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
    `session_id` BIGINT NOT NULL COMMENT '会话ID',
    `sender` VARCHAR(50) NOT NULL COMMENT '发送者：user, assistant',
    `content` TEXT NOT NULL COMMENT '消息内容',
    `type` VARCHAR(20) NOT NULL DEFAULT 'text' COMMENT '消息类型：text, image, audio, file',
    `file_url` VARCHAR(500) DEFAULT NULL COMMENT '文件URL（非文本消息）',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_session_id` (`session_id`),
    KEY `idx_created_at` (`created_at`),
    CONSTRAINT `fk_message_session` FOREIGN KEY (`session_id`) REFERENCES `session` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息表';

-- ============================================
-- 7. 课表表 (schedule) - Day 7 使用
-- ============================================
DROP TABLE IF EXISTS `schedule`;
CREATE TABLE `schedule` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '课表ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `course_name` VARCHAR(100) NOT NULL COMMENT '课程名称',
    `teacher` VARCHAR(50) DEFAULT NULL COMMENT '授课教师',
    `classroom` VARCHAR(50) DEFAULT NULL COMMENT '教室',
    `weekday` TINYINT NOT NULL COMMENT '星期几：1-7',
    `start_time` TIME NOT NULL COMMENT '开始时间',
    `end_time` TIME NOT NULL COMMENT '结束时间',
    `week_range` VARCHAR(50) DEFAULT NULL COMMENT '周次范围：如 1-16',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_weekday` (`weekday`),
    CONSTRAINT `fk_schedule_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课表表';

-- ============================================
-- 8. 成绩表 (score) - Day 7 使用
-- ============================================
DROP TABLE IF EXISTS `score`;
CREATE TABLE `score` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '成绩ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `course_name` VARCHAR(100) NOT NULL COMMENT '课程名称',
    `credit` DECIMAL(3,1) DEFAULT NULL COMMENT '学分',
    `score` DECIMAL(5,2) DEFAULT NULL COMMENT '成绩',
    `grade` VARCHAR(10) DEFAULT NULL COMMENT '等级：A, B, C, D, F',
    `semester` VARCHAR(20) DEFAULT NULL COMMENT '学期',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_semester` (`semester`),
    CONSTRAINT `fk_score_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='成绩表';

-- ============================================
-- 9. 一卡通表 (card) - Day 8 使用
-- ============================================
DROP TABLE IF EXISTS `card`;
CREATE TABLE `card` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '一卡通ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `card_number` VARCHAR(50) NOT NULL COMMENT '卡号',
    `balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '余额',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-停用，1-正常',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    KEY `idx_card_number` (`card_number`),
    CONSTRAINT `fk_card_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='一卡通表';

-- ============================================
-- 10. 消费记录表 (card_transaction) - Day 8 使用
-- ============================================
DROP TABLE IF EXISTS `card_transaction`;
CREATE TABLE `card_transaction` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '交易ID',
    `card_id` BIGINT NOT NULL COMMENT '一卡通ID',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '金额（正数-消费，负数-充值）',
    `type` VARCHAR(20) NOT NULL COMMENT '类型：consume, recharge',
    `location` VARCHAR(100) DEFAULT NULL COMMENT '消费地点',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '描述',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_card_id` (`card_id`),
    KEY `idx_created_at` (`created_at`),
    CONSTRAINT `fk_transaction_card` FOREIGN KEY (`card_id`) REFERENCES `card` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='一卡通消费记录表';

-- ============================================
-- 11. 公告表 (notice) - Day 8 使用
-- ============================================
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    `title` VARCHAR(200) NOT NULL COMMENT '标题',
    `content` TEXT NOT NULL COMMENT '内容',
    `category` VARCHAR(50) DEFAULT NULL COMMENT '分类',
    `publisher` VARCHAR(50) DEFAULT NULL COMMENT '发布者',
    `priority` TINYINT NOT NULL DEFAULT 0 COMMENT '优先级：0-普通，1-重要，2-紧急',
    `read_count` INT NOT NULL DEFAULT 0 COMMENT '阅读次数',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category`),
    KEY `idx_priority` (`priority`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公告表';

-- ============================================
-- 12. 报修表 (repair) - Day 9 使用
-- ============================================
DROP TABLE IF EXISTS `repair`;
CREATE TABLE `repair` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '报修ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `title` VARCHAR(200) NOT NULL COMMENT '报修标题',
    `description` TEXT NOT NULL COMMENT '报修描述',
    `location` VARCHAR(100) NOT NULL COMMENT '报修地点',
    `images` TEXT DEFAULT NULL COMMENT '图片URL列表（JSON格式）',
    `status` VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '状态：pending, processing, completed, cancelled',
    `handler` VARCHAR(50) DEFAULT NULL COMMENT '处理人',
    `handle_time` DATETIME DEFAULT NULL COMMENT '处理时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_created_at` (`created_at`),
    CONSTRAINT `fk_repair_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='报修表';

-- ============================================
-- 初始化数据（可选）
-- ============================================

-- 插入测试用户（密码：123456，BCrypt加密后）
-- INSERT INTO `user` (`username`, `password`, `phone`, `created_at`, `updated_at`) 
-- VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ1mC', '13800138000', NOW(), NOW());

-- ============================================
-- 数据库表结构创建完成
-- ============================================

