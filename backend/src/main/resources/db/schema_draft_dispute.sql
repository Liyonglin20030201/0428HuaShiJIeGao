-- 稿件草稿箱与版本管理表
-- 草稿表
CREATE TABLE IF NOT EXISTS `draft` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `artist_id` BIGINT NOT NULL COMMENT '画师ID',
    `order_id` BIGINT NULL COMMENT '关联订单ID',
    `title` VARCHAR(200) NOT NULL COMMENT '草稿标题',
    `version_name` VARCHAR(100) NOT NULL DEFAULT 'v1.0' COMMENT '版本名称',
    `content` TEXT NULL COMMENT '草稿内容描述',
    `file_url` VARCHAR(500) NULL COMMENT '草稿文件URL',
    `thumbnail_url` VARCHAR(500) NULL COMMENT '缩略图URL',
    `file_size` BIGINT NULL COMMENT '文件大小(字节)',
    `file_type` VARCHAR(50) NULL COMMENT '文件类型',
    `is_private` TINYINT DEFAULT 1 COMMENT '是否私有(1是0否)',
    `parent_id` BIGINT NULL COMMENT '父版本ID(用于版本链)',
    `version_number` INT DEFAULT 1 COMMENT '版本号',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_artist_id` (`artist_id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='草稿表';

-- 预览分享链接表
CREATE TABLE IF NOT EXISTS `preview_share` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `draft_id` BIGINT NOT NULL COMMENT '草稿ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `artist_id` BIGINT NOT NULL COMMENT '画师ID',
    `customer_id` BIGINT NOT NULL COMMENT '客户ID',
    `share_token` VARCHAR(100) NOT NULL COMMENT '分享令牌',
    `share_url` VARCHAR(500) NOT NULL COMMENT '分享链接',
    `expire_time` DATETIME NULL COMMENT '过期时间',
    `view_count` INT DEFAULT 0 COMMENT '浏览次数',
    `is_active` TINYINT DEFAULT 1 COMMENT '是否有效',
    `watermark_enabled` TINYINT DEFAULT 1 COMMENT '是否启用水印',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_share_token` (`share_token`),
    KEY `idx_draft_id` (`draft_id`),
    KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预览分享链接表';

-- 客户标注意见表
CREATE TABLE IF NOT EXISTS `draft_annotation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `share_id` BIGINT NOT NULL COMMENT '分享链接ID',
    `draft_id` BIGINT NOT NULL COMMENT '草稿ID',
    `customer_id` BIGINT NOT NULL COMMENT '客户ID',
    `annotation_text` TEXT NOT NULL COMMENT '标注内容',
    `position_x` DECIMAL(10,2) NULL COMMENT '标注位置X(百分比)',
    `position_y` DECIMAL(10,2) NULL COMMENT '标注位置Y(百分比)',
    `color` VARCHAR(20) NULL COMMENT '标注颜色',
    `page_number` INT DEFAULT 1 COMMENT '页码',
    `is_resolved` TINYINT DEFAULT 0 COMMENT '是否已解决',
    `resolved_time` DATETIME NULL COMMENT '解决时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_share_id` (`share_id`),
    KEY `idx_draft_id` (`draft_id`),
    KEY `idx_customer_id` (`customer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户标注意见表';

-- 正式稿件版本表
CREATE TABLE IF NOT EXISTS `submission_version` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `artist_id` BIGINT NOT NULL COMMENT '画师ID',
    `version_name` VARCHAR(100) NOT NULL COMMENT '版本名称',
    `version_number` INT DEFAULT 1 COMMENT '版本号',
    `description` TEXT NULL COMMENT '版本说明',
    `file_url` VARCHAR(500) NOT NULL COMMENT '高清原稿URL',
    `thumbnail_url` VARCHAR(500) NULL COMMENT '缩略图URL',
    `file_size` BIGINT NOT NULL COMMENT '文件大小',
    `file_type` VARCHAR(50) NULL COMMENT '文件类型',
    `preview_url` VARCHAR(500) NULL COMMENT '带水印预览图URL',
    `is_final` TINYINT DEFAULT 0 COMMENT '是否是最终版本',
    `deposit_paid` TINYINT DEFAULT 0 COMMENT '是否已付定金',
    `final_paid` TINYINT DEFAULT 0 COMMENT '是否已付尾款',
    `blockchain_proof` VARCHAR(500) NULL COMMENT '区块链存证哈希',
    `timestamp_proof` VARCHAR(500) NULL COMMENT '时间戳存证',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_artist_id` (`artist_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='正式稿件版本表';

-- 水印配置表
CREATE TABLE IF NOT EXISTS `watermark_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `artist_id` BIGINT NOT NULL COMMENT '画师ID',
    `watermark_text` VARCHAR(200) NULL COMMENT '水印文字',
    `include_customer_id` TINYINT DEFAULT 1 COMMENT '包含客户ID',
    `include_timestamp` TINYINT DEFAULT 1 COMMENT '包含时间戳',
    `watermark_position` VARCHAR(20) DEFAULT 'bottom_right' COMMENT '水印位置',
    `watermark_opacity` DECIMAL(3,2) DEFAULT 0.3 COMMENT '水印透明度',
    `watermark_color` VARCHAR(20) DEFAULT '#FFFFFF' COMMENT '水印颜色',
    `preview_resolution_scale` DECIMAL(5,2) DEFAULT 0.5 COMMENT '预览图分辨率比例',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_artist_id` (`artist_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='水印配置表';

-- 纠纷申诉表
CREATE TABLE IF NOT EXISTS `dispute` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `dispute_no` VARCHAR(50) NOT NULL COMMENT '纠纷编号',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `initiator_id` BIGINT NOT NULL COMMENT '发起人ID',
    `initiator_type` VARCHAR(20) NOT NULL COMMENT '发起人类型(CUSTOMER/ARTIST)',
    `respondent_id` BIGINT NOT NULL COMMENT '被申诉人ID',
    `title` VARCHAR(200) NOT NULL COMMENT '纠纷标题',
    `description` TEXT NOT NULL COMMENT '纠纷描述',
    `dispute_type` VARCHAR(50) NOT NULL COMMENT '纠纷类型',
    `evidence_urls` TEXT NULL COMMENT '证据文件URL(JSON数组)',
    `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态(PENDING_PROCESSING_RESOLVED_CLOSED)',
    `assigned_admin_id` BIGINT NULL COMMENT '分配的处理员ID',
    `process_content` TEXT NULL COMMENT '处理意见',
    `result` VARCHAR(50) NULL COMMENT '仲裁结果(PARTIAL_REFUND_FORCE_ACCEPT_DEDUCT_CREDIT_OTHER)',
    `refund_amount` DECIMAL(10,2) NULL COMMENT '退款金额',
    `deduct_credit_initiator` INT DEFAULT 0 COMMENT '扣除发起人信用分',
    `deduct_credit_respondent` INT DEFAULT 0 COMMENT '扣除被申诉人信用分',
    `add_to_blacklist_initiator` TINYINT DEFAULT 0 COMMENT '是否加入黑名单(发起人)',
    `add_to_blacklist_respondent` TINYINT DEFAULT 0 COMMENT '是否加入黑名单(被申诉人)',
    `process_time` DATETIME NULL COMMENT '处理时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_dispute_no` (`dispute_no`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_initiator_id` (`initiator_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='纠纷申诉表';

-- 纠纷证据关联表(聊天记录、稿件版本等)
CREATE TABLE IF NOT EXISTS `dispute_evidence` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `dispute_id` BIGINT NOT NULL COMMENT '纠纷ID',
    `evidence_type` VARCHAR(50) NOT NULL COMMENT '证据类型(CHAT_MESSAGE_SUBMISSION_QUOTE_OTHER)',
    `related_id` BIGINT NOT NULL COMMENT '关联ID',
    `description` VARCHAR(500) NULL COMMENT '证据说明',
    `file_url` VARCHAR(500) NULL COMMENT '证据文件URL',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_dispute_id` (`dispute_id`),
    KEY `idx_evidence_type` (`evidence_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='纠纷证据关联表';

-- 黑名单表
CREATE TABLE IF NOT EXISTS `blacklist` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `reason` VARCHAR(500) NOT NULL COMMENT '拉黑原因',
    `dispute_id` BIGINT NULL COMMENT '关联纠纷ID',
    `admin_id` BIGINT NOT NULL COMMENT '操作管理员ID',
    `is_permanent` TINYINT DEFAULT 0 COMMENT '是否永久拉黑',
    `expire_time` DATETIME NULL COMMENT '过期时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='黑名单表';
