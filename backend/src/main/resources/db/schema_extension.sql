-- 新增数据表：需求收藏表
CREATE TABLE IF NOT EXISTS `artist_favorite_requirement` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `artist_id` BIGINT NOT NULL COMMENT '画师ID',
    `requirement_id` BIGINT NOT NULL COMMENT '需求ID',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_artist_requirement` (`artist_id`, `requirement_id`),
    KEY `idx_artist_id` (`artist_id`),
    KEY `idx_requirement_id` (`requirement_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='画师收藏需求表';

-- 新增数据表：客户收藏画师表
CREATE TABLE IF NOT EXISTS `customer_favorite_artist` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `customer_id` BIGINT NOT NULL COMMENT '客户ID',
    `artist_id` BIGINT NOT NULL COMMENT '画师ID',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_customer_artist` (`customer_id`, `artist_id`),
    KEY `idx_customer_id` (`customer_id`),
    KEY `idx_artist_id` (`artist_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户收藏画师表';

-- 新增数据表：画师等级配置表
CREATE TABLE IF NOT EXISTS `artist_level` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `level_code` VARCHAR(20) NOT NULL COMMENT '等级编码',
    `level_name` VARCHAR(50) NOT NULL COMMENT '等级名称',
    `min_orders` INT NOT NULL DEFAULT 0 COMMENT '最低成交订单数',
    `min_good_rate` DECIMAL(5,2) NOT NULL DEFAULT 0.00 COMMENT '最低好评率',
    `min_on_time_rate` DECIMAL(5,2) NOT NULL DEFAULT 0.00 COMMENT '最低按时交付率',
    `max_breach_count` INT NOT NULL DEFAULT 999 COMMENT '最高违约次数',
    `recommend_weight` INT NOT NULL DEFAULT 1 COMMENT '推荐权重',
    `withdraw_fee_rate` DECIMAL(5,4) NOT NULL DEFAULT 0.0500 COMMENT '提现手续费率',
    `max_concurrent_orders` INT NOT NULL DEFAULT 3 COMMENT '最大同时接单数',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_level_code` (`level_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='画师等级配置表';

-- 新增数据表：画师等级记录表
CREATE TABLE IF NOT EXISTS `artist_level_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `artist_id` BIGINT NOT NULL COMMENT '画师ID',
    `level_code` VARCHAR(20) NOT NULL COMMENT '等级编码',
    `level_name` VARCHAR(50) NOT NULL COMMENT '等级名称',
    `total_orders` INT NOT NULL DEFAULT 0 COMMENT '累计成交订单数',
    `good_rate` DECIMAL(5,2) NOT NULL DEFAULT 0.00 COMMENT '好评率',
    `on_time_rate` DECIMAL(5,2) NOT NULL DEFAULT 0.00 COMMENT '按时交付率',
    `breach_count` INT NOT NULL DEFAULT 0 COMMENT '违约次数',
    `is_current` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否当前等级',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_artist_id` (`artist_id`),
    KEY `idx_is_current` (`is_current`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='画师等级记录表';

-- 新增数据表：聊天室表
CREATE TABLE IF NOT EXISTS `chat_room` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `room_no` VARCHAR(32) NOT NULL COMMENT '房间号',
    `room_type` VARCHAR(20) NOT NULL COMMENT '房间类型：QUOTE-报价洽谈, ORDER-订单沟通',
    `related_id` BIGINT DEFAULT NULL COMMENT '关联ID（报价ID或订单ID）',
    `customer_id` BIGINT NOT NULL COMMENT '客户ID',
    `artist_id` BIGINT NOT NULL COMMENT '画师ID',
    `last_message` TEXT COMMENT '最后一条消息',
    `last_message_time` DATETIME DEFAULT NULL COMMENT '最后消息时间',
    `is_active` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否活跃',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_room_no` (`room_no`),
    KEY `idx_customer_id` (`customer_id`),
    KEY `idx_artist_id` (`artist_id`),
    KEY `idx_related_id` (`related_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天室表';

-- 新增数据表：聊天消息表
CREATE TABLE IF NOT EXISTS `chat_message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `message_no` VARCHAR(32) NOT NULL COMMENT '消息编号',
    `room_id` BIGINT NOT NULL COMMENT '聊天室ID',
    `sender_id` BIGINT NOT NULL COMMENT '发送者ID',
    `receiver_id` BIGINT NOT NULL COMMENT '接收者ID',
    `message_type` VARCHAR(20) NOT NULL COMMENT '消息类型：TEXT-文字, IMAGE-图片, FILE-文件, QUOTE_TEMPLATE-报价模板, SYSTEM-系统消息',
    `content` TEXT COMMENT '消息内容',
    `file_url` VARCHAR(500) DEFAULT NULL COMMENT '文件URL',
    `file_name` VARCHAR(200) DEFAULT NULL COMMENT '文件名',
    `file_size` BIGINT DEFAULT NULL COMMENT '文件大小',
    `quote_data` TEXT COMMENT '报价模板数据（JSON）',
    `is_read` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已读',
    `read_time` DATETIME DEFAULT NULL COMMENT '阅读时间',
    `is_withdrawn` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否撤回',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_message_no` (`message_no`),
    KEY `idx_room_id` (`room_id`),
    KEY `idx_sender_id` (`sender_id`),
    KEY `idx_receiver_id` (`receiver_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天消息表';

-- 初始化画师等级数据
INSERT INTO `artist_level` (`level_code`, `level_name`, `min_orders`, `min_good_rate`, `min_on_time_rate`, `max_breach_count`, `recommend_weight`, `withdraw_fee_rate`, `max_concurrent_orders`) VALUES
('JUNIOR', '初级画师', 0, 0.00, 0.00, 999, 1, 0.0500, 3),
('INTERMEDIATE', '中级画师', 10, 85.00, 80.00, 2, 2, 0.0300, 5),
('SENIOR', '高级画师', 30, 92.00, 90.00, 1, 3, 0.0200, 8),
('SIGNED', '签约画师', 50, 95.00, 95.00, 0, 5, 0.0050, 15);
