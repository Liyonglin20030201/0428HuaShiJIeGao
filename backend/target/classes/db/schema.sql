-- 创建数据库
CREATE DATABASE IF NOT EXISTS artist_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE artist_platform;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(100) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `role` VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER' COMMENT '角色：ADMIN-管理员, ARTIST-画师, CUSTOMER-客户',
    `credit_score` INT NOT NULL DEFAULT 100 COMMENT '信用积分',
    `balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '账户余额',
    `is_enabled` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_email` (`email`),
    KEY `idx_role` (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 画师信息表
CREATE TABLE IF NOT EXISTS `artist_profile` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `intro` TEXT COMMENT '个人简介',
    `specialties` VARCHAR(500) COMMENT '擅长领域，多个用逗号分隔',
    `experience_years` INT DEFAULT 0 COMMENT '从业年限',
    `portfolio_count` INT DEFAULT 0 COMMENT '作品数量',
    `complete_orders` INT DEFAULT 0 COMMENT '完成订单数',
    `avg_rating` DECIMAL(3,2) DEFAULT 5.00 COMMENT '平均评分',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    KEY `idx_avg_rating` (`avg_rating`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='画师信息表';

-- 画师作品表
CREATE TABLE IF NOT EXISTS `portfolio` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `artist_id` BIGINT NOT NULL COMMENT '画师ID',
    `title` VARCHAR(200) NOT NULL COMMENT '作品标题',
    `description` TEXT COMMENT '作品描述',
    `cover_image` VARCHAR(500) NOT NULL COMMENT '封面图片URL',
    `images` TEXT COMMENT '图片URL列表，JSON格式',
    `tags` VARCHAR(500) COMMENT '标签，多个用逗号分隔',
    `price_range` VARCHAR(100) DEFAULT NULL COMMENT '价格范围示例',
    `view_count` INT NOT NULL DEFAULT 0 COMMENT '浏览量',
    `like_count` INT NOT NULL DEFAULT 0 COMMENT '点赞数',
    `is_public` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否公开',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_artist_id` (`artist_id`),
    KEY `idx_tags` (`tags`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='画师作品表';

-- 约稿需求表
CREATE TABLE IF NOT EXISTS `requirement` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `customer_id` BIGINT NOT NULL COMMENT '客户ID',
    `title` VARCHAR(200) NOT NULL COMMENT '需求标题',
    `description` TEXT COMMENT '需求详细描述',
    `category` VARCHAR(50) DEFAULT NULL COMMENT '需求分类',
    `budget_min` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '预算最低',
    `budget_max` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '预算最高',
    `deadline` DATE DEFAULT NULL COMMENT '截止日期',
    `reference_images` TEXT COMMENT '参考图片URL列表，JSON格式',
    `tags` VARCHAR(500) COMMENT '标签，多个用逗号分隔',
    `status` INT NOT NULL DEFAULT 0 COMMENT '状态：0-待报价, 1-报价中, 2-已选择画师, 3-已完成, 8-已取消',
    `is_public` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否公开',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_customer_id` (`customer_id`),
    KEY `idx_status` (`status`),
    KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='约稿需求表';

-- 报价表
CREATE TABLE IF NOT EXISTS `quote` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `requirement_id` BIGINT NOT NULL COMMENT '需求ID',
    `artist_id` BIGINT NOT NULL COMMENT '画师ID',
    `price` DECIMAL(10,2) NOT NULL COMMENT '报价金额',
    `deposit_ratio` DECIMAL(3,2) NOT NULL DEFAULT 0.50 COMMENT '定金比例',
    `delivery_days` INT NOT NULL COMMENT '预计交付天数',
    `description` TEXT COMMENT '报价说明',
    `status` INT NOT NULL DEFAULT 0 COMMENT '状态：0-待审核, 1-已中标, 2-未中标',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_requirement_artist` (`requirement_id`, `artist_id`),
    KEY `idx_requirement_id` (`requirement_id`),
    KEY `idx_artist_id` (`artist_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报价表';

-- 订单表
CREATE TABLE IF NOT EXISTS `orders` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单编号',
    `requirement_id` BIGINT DEFAULT NULL COMMENT '需求ID',
    `quote_id` BIGINT DEFAULT NULL COMMENT '报价ID',
    `customer_id` BIGINT NOT NULL COMMENT '客户ID',
    `artist_id` BIGINT NOT NULL COMMENT '画师ID',
    `title` VARCHAR(200) NOT NULL COMMENT '订单标题',
    `description` TEXT COMMENT '订单描述',
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    `deposit_amount` DECIMAL(10,2) NOT NULL COMMENT '定金金额',
    `balance_amount` DECIMAL(10,2) NOT NULL COMMENT '尾款金额',
    `delivery_days` INT DEFAULT NULL COMMENT '预计交付天数',
    `status` INT NOT NULL DEFAULT 0 COMMENT '订单状态',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_customer_id` (`customer_id`),
    KEY `idx_artist_id` (`artist_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 支付记录表
CREATE TABLE IF NOT EXISTS `payment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `payment_no` VARCHAR(32) NOT NULL COMMENT '支付单号',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    `payment_type` VARCHAR(20) NOT NULL COMMENT '支付类型：DEPOSIT-定金, BALANCE-尾款',
    `pay_method` VARCHAR(20) NOT NULL DEFAULT 'ALIPAY' COMMENT '支付方式',
    `trade_no` VARCHAR(100) DEFAULT NULL COMMENT '第三方交易号',
    `status` INT NOT NULL DEFAULT 0 COMMENT '支付状态',
    `paid_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_payment_no` (`payment_no`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

-- 稿件表
CREATE TABLE IF NOT EXISTS `submission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `artist_id` BIGINT NOT NULL COMMENT '画师ID',
    `version` INT NOT NULL DEFAULT 1 COMMENT '版本号',
    `description` TEXT COMMENT '稿件说明',
    `preview_images` TEXT COMMENT '预览图片URL列表，JSON格式',
    `source_files` TEXT COMMENT '源文件URL列表，JSON格式，验收后可下载',
    `is_accepted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已验收',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_artist_id` (`artist_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='稿件表';

-- 订单评价表
CREATE TABLE IF NOT EXISTS `review` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `customer_id` BIGINT NOT NULL COMMENT '客户ID',
    `artist_id` BIGINT NOT NULL COMMENT '画师ID',
    `rating` INT NOT NULL DEFAULT 5 COMMENT '评分：1-5星',
    `content` TEXT COMMENT '评价内容',
    `images` TEXT COMMENT '评价图片URL列表，JSON格式',
    `is_anonymous` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否匿名',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_id` (`order_id`),
    KEY `idx_artist_id` (`artist_id`),
    KEY `idx_rating` (`rating`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单评价表';

-- 消息通知表
CREATE TABLE IF NOT EXISTS `notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '接收用户ID',
    `title` VARCHAR(200) NOT NULL COMMENT '消息标题',
    `content` TEXT COMMENT '消息内容',
    `type` VARCHAR(50) NOT NULL COMMENT '消息类型',
    `related_id` BIGINT DEFAULT NULL COMMENT '关联ID（订单ID/需求ID等）',
    `is_read` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已读',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_is_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息通知表';

-- 提现申请表
CREATE TABLE IF NOT EXISTS `withdraw` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `withdraw_no` VARCHAR(32) NOT NULL COMMENT '提现单号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID（画师）',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '提现金额',
    `bank_name` VARCHAR(100) DEFAULT NULL COMMENT '银行名称',
    `bank_account` VARCHAR(50) DEFAULT NULL COMMENT '银行账号',
    `account_name` VARCHAR(100) DEFAULT NULL COMMENT '账户名',
    `alipay_account` VARCHAR(100) DEFAULT NULL COMMENT '支付宝账号',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `status` INT NOT NULL DEFAULT 0 COMMENT '状态',
    `admin_id` BIGINT DEFAULT NULL COMMENT '审核管理员ID',
    `admin_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
    `transfer_time` DATETIME DEFAULT NULL COMMENT '转账时间',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_withdraw_no` (`withdraw_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='提现申请表';

-- 积分变动记录表
CREATE TABLE IF NOT EXISTS `credit_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `amount` INT NOT NULL COMMENT '变动积分（正为增加，负为减少）',
    `type` VARCHAR(50) NOT NULL COMMENT '变动类型',
    `related_id` BIGINT DEFAULT NULL COMMENT '关联ID',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分变动记录表';

-- 余额变动记录表
CREATE TABLE IF NOT EXISTS `balance_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '变动金额（正为增加，负为减少）',
    `type` VARCHAR(50) NOT NULL COMMENT '变动类型',
    `related_id` BIGINT DEFAULT NULL COMMENT '关联ID',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='余额变动记录表';

-- 初始化管理员账户（密码：admin123，BCrypt加密）
INSERT INTO `user` (`username`, `password`, `nickname`, `role`, `is_enabled`)
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '系统管理员', 'ADMIN', 1);
