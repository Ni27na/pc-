-- ============================================
-- 生活记账本 数据库初始化脚本
-- 数据库：bookkeeper
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS bookkeeper DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bookkeeper;

-- ============================================
-- 1. 用户表
-- ============================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================
-- 2. 分类表
-- ============================================
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `icon` VARCHAR(50) DEFAULT NULL COMMENT '分类图标',
    `type` TINYINT NOT NULL COMMENT '类型 1-支出 2-收入',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID（NULL表示系统默认分类）',
    `sort_order` INT DEFAULT 0 COMMENT '排序序号',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';

-- ============================================
-- 3. 记账记录表
-- ============================================
DROP TABLE IF EXISTS `record`;
CREATE TABLE `record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `category_id` BIGINT NOT NULL COMMENT '分类ID',
    `amount` DECIMAL(12,2) NOT NULL COMMENT '金额',
    `type` TINYINT NOT NULL COMMENT '类型 1-支出 2-收入',
    `record_date` DATE NOT NULL COMMENT '记账日期',
    `remark` VARCHAR(200) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_record_date` (`record_date`),
    KEY `idx_user_type` (`user_id`, `type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='记账记录表';

-- ============================================
-- 4. 预算表
-- ============================================
DROP TABLE IF EXISTS `budget`;
CREATE TABLE `budget` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '预算ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `month` VARCHAR(7) NOT NULL COMMENT '月份 格式：2024-01',
    `amount` DECIMAL(12,2) NOT NULL COMMENT '预算金额',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_month` (`user_id`, `month`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预算表';

-- ============================================
-- 插入默认分类数据（支出类）
-- ============================================
INSERT INTO `category` (`name`, `icon`, `type`, `sort_order`) VALUES
('餐饮', '🍜', 1, 1),
('交通', '🚌', 1, 2),
('购物', '🛒', 1, 3),
('住房', '🏠', 1, 4),
('娱乐', '🎮', 1, 5),
('医疗', '💊', 1, 6),
('教育', '📚', 1, 7),
('通讯', '📱', 1, 8),
('服饰', '👔', 1, 9),
('美容', '💄', 1, 10),
('运动', '⚽', 1, 11),
('宠物', '🐱', 1, 12),
('其他支出', '📝', 1, 99);

-- ============================================
-- 插入默认分类数据（收入类）
-- ============================================
INSERT INTO `category` (`name`, `icon`, `type`, `sort_order`) VALUES
('工资', '💰', 2, 1),
('奖金', '🎁', 2, 2),
('兼职', '💼', 2, 3),
('理财', '📈', 2, 4),
('红包', '🧧', 2, 5),
('退款', '💳', 2, 6),
('其他收入', '📝', 2, 99);