-- 记账小程序数据库初始化脚本
-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 创建数据库
CREATE DATABASE IF NOT EXISTS ledger_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE ledger_db;

-- 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `openid` VARCHAR(64) DEFAULT NULL COMMENT '微信openid',
    `nickname` VARCHAR(64) DEFAULT '微信用户' COMMENT '昵称',
    `avatar_url` VARCHAR(512) DEFAULT NULL COMMENT '头像URL',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `username` VARCHAR(64) DEFAULT NULL COMMENT '管理员用户名',
    `password` VARCHAR(128) DEFAULT NULL COMMENT '管理员密码',
    `role` TINYINT DEFAULT 0 COMMENT '角色: 0-普通用户 1-管理员',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_openid` (`openid`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 分类表
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID(NULL表示系统默认分类)',
    `name` VARCHAR(32) NOT NULL COMMENT '分类名称',
    `icon` VARCHAR(64) DEFAULT 'icon-default' COMMENT '图标',
    `type` TINYINT NOT NULL COMMENT '类型: 0-支出 1-收入',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `is_default` TINYINT DEFAULT 0 COMMENT '是否默认: 0-自定义 1-系统默认',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='分类表';

-- 账单表
DROP TABLE IF EXISTS `bill`;
CREATE TABLE `bill` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `category_id` BIGINT NOT NULL COMMENT '分类ID',
    `type` TINYINT NOT NULL COMMENT '类型: 0-支出 1-收入',
    `amount` DECIMAL(12,2) NOT NULL COMMENT '金额',
    `remark` VARCHAR(256) DEFAULT NULL COMMENT '备注',
    `bill_date` DATE NOT NULL COMMENT '账单日期',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_bill_date` (`bill_date`),
    KEY `idx_user_date` (`user_id`, `bill_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='账单表';

-- 操作日志表
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `module` VARCHAR(64) NOT NULL COMMENT '模块',
    `action` VARCHAR(64) NOT NULL COMMENT '操作',
    `content` VARCHAR(512) DEFAULT NULL COMMENT '操作内容',
    `ip` VARCHAR(64) DEFAULT NULL COMMENT 'IP地址',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- 初始化管理员账号 (密码: admin123)
INSERT INTO `user` (`username`, `password`, `nickname`, `role`) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKzOfgaG', '系统管理员', 1);

-- 初始化默认支出分类
INSERT INTO `category` (`name`, `icon`, `type`, `sort_order`, `is_default`) VALUES 
('餐饮', 'icon-food', 0, 1, 1),
('交通', 'icon-traffic', 0, 2, 1),
('购物', 'icon-shopping', 0, 3, 1),
('娱乐', 'icon-entertainment', 0, 4, 1),
('居住', 'icon-house', 0, 5, 1),
('医疗', 'icon-medical', 0, 6, 1),
('教育', 'icon-education', 0, 7, 1),
('通讯', 'icon-phone', 0, 8, 1),
('其他支出', 'icon-other', 0, 99, 1);

-- 初始化默认收入分类
INSERT INTO `category` (`name`, `icon`, `type`, `sort_order`, `is_default`) VALUES 
('工资', 'icon-salary', 1, 1, 1),
('奖金', 'icon-bonus', 1, 2, 1),
('理财', 'icon-finance', 1, 3, 1),
('兼职', 'icon-parttime', 1, 4, 1),
('红包', 'icon-redpacket', 1, 5, 1),
('其他收入', 'icon-other', 1, 99, 1);

-- 预算表
DROP TABLE IF EXISTS `budget`;
CREATE TABLE `budget` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `category_id` BIGINT DEFAULT NULL COMMENT '分类ID(NULL表示总预算)',
    `budget_year` INT NOT NULL COMMENT '预算年份',
    `budget_month` INT NOT NULL COMMENT '预算月份',
    `amount` DECIMAL(12,2) NOT NULL COMMENT '预算金额',
    `warn_threshold` TINYINT DEFAULT 80 COMMENT '预警阈值(百分比)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_month_category` (`user_id`, `budget_year`, `budget_month`, `category_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_year_month` (`budget_year`, `budget_month`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预算表';
