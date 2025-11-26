SET NAMES utf8mb4;
SET time_zone = '+08:00';

drop database SuddenDisasterRescue;

create database SuddenDisasterRescue;

use SuddenDisasterRescue;
-- =====================================================
-- SuddenDisasterRescue - Core DB Init (RBAC/通知/主线任务)
-- =====================================================

-- =========================
-- 用户与认证 模块
-- =========================
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(64) NOT NULL COMMENT '用户名（唯一）',
  `nickname` VARCHAR(64) DEFAULT NULL COMMENT '昵称',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号（唯一）',
  `email` VARCHAR(128) DEFAULT NULL COMMENT '邮箱（唯一）',
  `avatar_url` VARCHAR(512) DEFAULT NULL COMMENT '头像URL',
  `password_hash` VARCHAR(128) NOT NULL COMMENT '密码哈希',
  `user_type` VARCHAR(32) NOT NULL DEFAULT 'user' COMMENT '用户类型：user|volunteer|team_member|admin',
  `status` VARCHAR(32) NOT NULL DEFAULT 'active' COMMENT '状态：active|disabled|pending',
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_username` (`username`),
  UNIQUE KEY `uk_user_phone` (`phone`),
  UNIQUE KEY `uk_user_email` (`email`),
  KEY `idx_user_status` (`status`),
  KEY `idx_user_type_status` (`user_type`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

CREATE TABLE IF NOT EXISTS `oauth_account` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '关联用户ID',
  `provider` VARCHAR(32) NOT NULL COMMENT '登录提供方：WECHAT_MP等',
  `open_id` VARCHAR(64) NOT NULL COMMENT '第三方OpenID（微信openid）',
  `union_id` VARCHAR(64) DEFAULT NULL COMMENT '第三方UnionID（微信unionid，可空）',
  `session_key` VARCHAR(128) DEFAULT NULL COMMENT '最近一次SessionKey（用于解密手机号等）',
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_oauth_provider_openid` (`provider`, `open_id`),
  CONSTRAINT `fk_oauth_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='第三方OAuth账户映射表（微信等）';

-- =========================
-- 灾情详情
-- =========================
CREATE TABLE IF NOT EXISTS `disaster_event` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` VARCHAR(128) NOT NULL COMMENT '灾情标题（聚合生成）',
  `ai_level` TINYINT UNSIGNED NOT NULL COMMENT 'AI综合等级（1-5）',
  `center_latitude` DECIMAL(10,6) NOT NULL COMMENT '中心纬度（聚合结果）',
  `center_longitude` DECIMAL(10,6) NOT NULL COMMENT '中心经度（聚合结果）',
  `alert_radius_m` INT UNSIGNED NOT NULL DEFAULT 100 COMMENT '警戒圈半径（米）',
  `intensity` TINYINT UNSIGNED NOT NULL DEFAULT 3 COMMENT '强度（1-5）',
  `media_merged_urls` JSON DEFAULT NULL COMMENT '合成媒体链接（如360°漫游）',
  `verified_by_user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '验证人用户ID（管理员）',
  `verified_at` DATETIME(6) DEFAULT NULL COMMENT '验证时间',
  `verify_source` VARCHAR(128) DEFAULT NULL COMMENT '验证来源（如新闻API）',
  `status` VARCHAR(32) NOT NULL DEFAULT 'open' COMMENT '状态：open|in_progress|resolved|closed',
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_event_status_created` (`status`, `created_at`),
  KEY `idx_event_center_lat_lng` (`center_latitude`, `center_longitude`),
  CONSTRAINT `fk_event_verified_user` FOREIGN KEY (`verified_by_user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='灾情详情（聚合）表';

-- =========================
-- 灾情上报
-- =========================
CREATE TABLE IF NOT EXISTS `disaster_report` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `reporter_user_id` BIGINT UNSIGNED NOT NULL COMMENT '上报人用户ID',
  `template_code` VARCHAR(32) DEFAULT NULL COMMENT '上报模板编码（如：火灾模板）',
  `title` VARCHAR(128) NOT NULL COMMENT '上报标题',
  `description` TEXT COMMENT '详细描述',
  `level` TINYINT UNSIGNED NOT NULL COMMENT '灾害等级（1-5，用户选择或系统推断）',
  `latitude` DECIMAL(10,6) NOT NULL COMMENT '纬度（GCJ-02）',
  `longitude` DECIMAL(10,6) NOT NULL COMMENT '经度（GCJ-02）',
  `address` VARCHAR(256) DEFAULT NULL COMMENT '地址（逆地理编码）',
  `media_urls` JSON DEFAULT NULL COMMENT '媒体链接（图片/视频）',
  `status` VARCHAR(32) NOT NULL DEFAULT 'pending' COMMENT '状态：pending|verified|assigned|resolved|rejected',
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_report_status_created` (`status`, `created_at`),
  KEY `idx_report_level` (`level`),
  KEY `idx_report_lat_lng` (`latitude`, `longitude`),
  CONSTRAINT `fk_report_user` FOREIGN KEY (`reporter_user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='灾情上报表';

-- 上报与详情映射（用于聚合后的事件与原始上报关联）
CREATE TABLE IF NOT EXISTS `disaster_event_report` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `event_id` BIGINT UNSIGNED NOT NULL COMMENT '灾情详情ID',
  `report_id` BIGINT UNSIGNED NOT NULL COMMENT '上报记录ID',
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_event_report` (`event_id`, `report_id`),
  KEY `idx_event_id` (`event_id`),
  KEY `idx_report_id` (`report_id`),
  CONSTRAINT `fk_event_report_event` FOREIGN KEY (`event_id`) REFERENCES `disaster_event` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_event_report_report` FOREIGN KEY (`report_id`) REFERENCES `disaster_report` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='灾情详情-上报记录映射表';

-- =========================
-- 任务与队伍 模块
-- =========================
CREATE TABLE IF NOT EXISTS `team` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `code` VARCHAR(64) NOT NULL COMMENT '队伍编码（唯一）',
  `name` VARCHAR(128) NOT NULL COMMENT '队伍名称（中文）',
  `leader_user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '队长用户ID',
  `status` VARCHAR(32) NOT NULL DEFAULT 'active' COMMENT '状态：active|disabled',
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_team_code` (`code`),
  KEY `idx_team_leader` (`leader_user_id`),
  CONSTRAINT `fk_team_leader_user` FOREIGN KEY (`leader_user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='救援队伍表';

CREATE TABLE IF NOT EXISTS `team_member` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `team_id` BIGINT UNSIGNED NOT NULL,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `role` VARCHAR(32) DEFAULT NULL,
  `status` VARCHAR(16) NOT NULL DEFAULT 'active',
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  KEY `idx_tm_team` (`team_id`),
  KEY `idx_tm_user` (`user_id`),
  CONSTRAINT `fk_tm_team` FOREIGN KEY (`team_id`) REFERENCES `team`(`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_tm_user` FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `task` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `event_id` BIGINT UNSIGNED NOT NULL COMMENT '关联灾情详情ID',
  `title` VARCHAR(128) NOT NULL COMMENT '任务标题',
  `type` VARCHAR(64) NOT NULL COMMENT '任务类型：evacuation|firefight|medical|traffic|command',
  `priority` TINYINT UNSIGNED NOT NULL DEFAULT 3 COMMENT '优先级（1-5）',
  `description` TEXT COMMENT '任务描述',
  `status` VARCHAR(32) NOT NULL DEFAULT 'created' COMMENT '状态：created|assigned|in_progress|completed|cancelled',
  `created_by_user_id` BIGINT UNSIGNED NOT NULL COMMENT '创建人用户ID（管理员）',
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_task_event` (`event_id`),
  KEY `idx_task_status_priority` (`status`, `priority`),
  CONSTRAINT `fk_task_event` FOREIGN KEY (`event_id`) REFERENCES `disaster_event` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_task_creator_user` FOREIGN KEY (`created_by_user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='救援任务表';

CREATE TABLE IF NOT EXISTS `task_assignment` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_id` BIGINT UNSIGNED NOT NULL COMMENT '任务ID',
  `assignee_type` VARCHAR(32) NOT NULL COMMENT '指派类型：volunteer|team|user',
  `assignee_user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '指派用户ID（志愿者/用户）',
  `assignee_team_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '指派队伍ID（救援队）',
  `role_hint` VARCHAR(64) DEFAULT NULL COMMENT '角色提示（如：疏散/医疗/消防）',
  `status` VARCHAR(32) NOT NULL DEFAULT 'assigned' COMMENT '状态：assigned|accepted|rejected|in_progress|completed|cancelled',
  `accepted_at` DATETIME(6) DEFAULT NULL COMMENT '接受时间',
  `started_at` DATETIME(6) DEFAULT NULL COMMENT '开始时间',
  `finished_at` DATETIME(6) DEFAULT NULL COMMENT '完成时间',
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_assignment_task` (`task_id`),
  KEY `idx_assignment_user` (`assignee_user_id`),
  KEY `idx_assignment_team` (`assignee_team_id`),
  CONSTRAINT `fk_assignment_task` FOREIGN KEY (`task_id`) REFERENCES `task` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_assignment_user` FOREIGN KEY (`assignee_user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `fk_assignment_team` FOREIGN KEY (`assignee_team_id`) REFERENCES `team` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='任务指派表';

CREATE TABLE IF NOT EXISTS `command` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_id` BIGINT UNSIGNED NOT NULL COMMENT '任务ID',
  `target_user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '目标用户ID（可空）',
  `target_team_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '目标队伍ID（可空）',
  `content` TEXT NOT NULL COMMENT '指令内容（语音转文字）',
  `status` VARCHAR(32) NOT NULL DEFAULT 'issued' COMMENT '状态：issued|acknowledged|completed|cancelled',
  `issued_by_user_id` BIGINT UNSIGNED NOT NULL COMMENT '发布人用户ID（管理员）',
  `issued_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '发布时刻',
  `acknowledged_at` DATETIME(6) DEFAULT NULL COMMENT '确认时刻',
  `completed_at` DATETIME(6) DEFAULT NULL COMMENT '完成时刻',
  PRIMARY KEY (`id`),
  KEY `idx_command_task` (`task_id`),
  KEY `idx_command_target_user` (`target_user_id`),
  KEY `idx_command_target_team` (`target_team_id`),
  CONSTRAINT `fk_command_task` FOREIGN KEY (`task_id`) REFERENCES `task` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_command_target_user` FOREIGN KEY (`target_user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `fk_command_target_team` FOREIGN KEY (`target_team_id`) REFERENCES `team` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `fk_command_issuer_user` FOREIGN KEY (`issued_by_user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='指令表';

-- =========================
-- 通知 模块
-- =========================
CREATE TABLE IF NOT EXISTS `message_template` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `code` VARCHAR(64) NOT NULL COMMENT '模板编码（唯一）',
  `channel` VARCHAR(32) NOT NULL COMMENT '渠道：platform_notice|announcement|sms|email',
  `title` VARCHAR(128) NOT NULL COMMENT '标题（用于平台/邮箱）',
  `content_template` VARCHAR(2048) NOT NULL COMMENT '内容模板（可含占位符，<=2048）',
  `enabled` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_template_code` (`code`),
  KEY `idx_template_channel_enabled` (`channel`, `enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知模板表';

CREATE TABLE IF NOT EXISTS `push_strategy` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role` VARCHAR(255) DEFAULT NULL COMMENT '角色',
  `user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '用户ID',
  `template_id` BIGINT UNSIGNED NOT NULL COMMENT '模板ID',
  `channel` VARCHAR(32) NOT NULL COMMENT '渠道：platform_notice|announcement|sms|email',
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_strategy_user` (`user_id`),
  KEY `idx_strategy_template` (`template_id`),
  CONSTRAINT `fk_strategy_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `fk_strategy_template` FOREIGN KEY (`template_id`) REFERENCES `message_template` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='推送策略表（策略模式）';

CREATE TABLE IF NOT EXISTS `message_record` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `scene_code` VARCHAR(64) NOT NULL COMMENT '场景编码（触发来源）',
  `channel` VARCHAR(32) NOT NULL COMMENT '渠道：platform_notice|announcement|sms|email',
  `title` VARCHAR(128) NOT NULL COMMENT '标题（平台/邮箱用）',
  `content` VARCHAR(2048) NOT NULL COMMENT '实际发送内容（<=2048）',
  `audience_type` VARCHAR(32) NOT NULL DEFAULT 'USER' COMMENT '受众类型：USER|ROLE|ALL',
  `receiver_user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '接收用户ID（USER时使用）',
  `status` VARCHAR(32) NOT NULL DEFAULT 'pending' COMMENT '状态：pending|sent|delivered|failed',
  `trace_id` VARCHAR(64) DEFAULT NULL COMMENT '调用链追踪ID（用于排障）',
  `sent_at` DATETIME(6) DEFAULT NULL COMMENT '发送时间',
  `delivered_at` DATETIME(6) DEFAULT NULL COMMENT '送达时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已软删除',
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_record_scene_channel` (`scene_code`, `channel`),
  KEY `idx_record_status_sent` (`status`, `sent_at`),
  KEY `idx_record_receiver_user` (`receiver_user_id`),
  CONSTRAINT `fk_record_user` FOREIGN KEY (`receiver_user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知记录表（日志）';

-- ========================================
-- 申请成为志愿者表
-- ========================================
CREATE TABLE IF NOT EXISTS `volunteer_application` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `applicant_user_id` BIGINT UNSIGNED NOT NULL,
    `status` VARCHAR(16) NOT NULL DEFAULT '申请中',
    `remark` VARCHAR(512) DEFAULT NULL,
    `media_urls` TEXT DEFAULT NULL,
    `reviewed_by_user_id` BIGINT UNSIGNED DEFAULT NULL,
    `reviewer_comment` VARCHAR(512) DEFAULT NULL,
    `reviewed_at` DATETIME(6) DEFAULT NULL,
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_va_user` (`applicant_user_id`),
    KEY `idx_va_status` (`status`),
    CONSTRAINT `fk_va_user` FOREIGN KEY (`applicant_user_id`) REFERENCES `user`(`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT `fk_va_reviewer` FOREIGN KEY (`reviewed_by_user_id`) REFERENCES `user`(`id`) ON DELETE SET NULL ON UPDATE RESTRICT
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========================================
-- 1. 用户表（含管理员、志愿者、救援队员）
-- ========================================
INSERT INTO `user` (`id`, `username`, `nickname`, `phone`, `email`, `password_hash`, `user_type`, `status`) VALUES
(1,  'admin',        '总指挥官',      '13800000001', 'admin@rescue.cn',   'pbkdf2:sha256:600000$xxx$yyy', 'admin',        'active'),
(2,  'leader001',    '李队长',        '13807791234', 'li@beihairescue.com', 'pbkdf2:sha256:600000$xxx$yyy', 'team_member', 'active'),
(3,  'volunteer001', '北海小王',      '13907795678', NULL,                'pbkdf2:sha256:600000$xxx$yyy', 'volunteer',   'active'),
(4,  'volunteer002', '阿珊',          '17707798888', NULL,                'pbkdf2:sha256:600000$xxx$yyy', 'volunteer',   'active'),
(5,  'user001',      '北海市民张先生','15507792345', NULL,                'pbkdf2:sha256:600000$xxx$yyy', 'user',        'active'),
(6,  'team002',      '王副队长',      '13607791111', NULL,                'pbkdf2:sha256:600000$xxx$yyy', 'team_member', 'active');

-- ========================================
-- 2. 救援队伍
-- ========================================
INSERT INTO `team` (`code`, `name`, `leader_user_id`, `status`) VALUES
('BH-FIRE-01',   '北海市消防救援大队海城中队', 2, 'active'),
('BH-BLUE-01',   '北海蓝天救援队',            6, 'active');

INSERT INTO `team_member` (`team_id`,`user_id`,`role`,`status`)
SELECT t.id, 2, '队长', 'active' FROM `team` t WHERE t.code='BH-FIRE-01';
INSERT INTO `team_member` (`team_id`,`user_id`,`role`,`status`)
SELECT t.id, 3, '队员', 'active' FROM `team` t WHERE t.code='BH-FIRE-01';
INSERT INTO `team_member` (`team_id`,`user_id`,`role`,`status`)
SELECT t.id, 6, '队长', 'active' FROM `team` t WHERE t.code='BH-BLUE-01';
INSERT INTO `team_member` (`team_id`,`user_id`,`role`,`status`)
SELECT t.id, 4, '队员', 'active' FROM `team` t WHERE t.code='BH-BLUE-01';

-- ========================================
-- 3. 灾情上报（市民/志愿者上报）
-- 坐标全部为真实北海市坐标（GCJ-02）
-- ========================================
INSERT INTO `disaster_report` (
  `reporter_user_id`, `template_code`, `title`, `description`, `level`, 
  `latitude`, `longitude`, `address`, 
  `media_urls`, `status`
) VALUES
(5, 'fire', '北海银滩附近商铺起火', '银滩一商业街后巷电线起火，已有明火和浓烟，请迅速救援！', 4,
 21.951256, 109.281456, '广西北海市银海区银滩镇银滩大道商业街后巷',
 '["https://rescue.oss/2025/fire_silverbeach_1.jpg","https://rescue.oss/2025/fire_silverbeach_video.mp4"]', 'verified'),

(3, 'flood', '海城区云南路积水严重', '暴雨后云南路与北部湾路交汇处积水超1米，多辆车被困', 3,
 21.482345, 109.117890, '广西北海市海城区云南路与北部湾中路交叉口',
 '["https://rescue.oss/2025/flood_yunnanlu_1.jpg","https://rescue.oss/2025/flood_yunnanlu_2.jpg"]', 'verified'),

(4, 'collapse', '合浦县廉州镇老楼坍塌', '廉州镇解放路一栋80年代老楼部分坍塌，可能有人被困', 5,
 21.662345, 109.203456, '广西北海市合浦县廉州镇解放路128号',
 '["https://rescue.oss/2025/collapse_lian_zhou.jpg"]', 'verified');

-- ========================================
-- 4. 灾情聚合事件（AI+人工验证后生成）
-- ========================================
INSERT INTO `disaster_event` (
  `title`, `ai_level`, `center_latitude`, `center_longitude`, `alert_radius_m`, `intensity`,
  `media_merged_urls`, `verified_by_user_id`, `verified_at`, `verify_source`, `status`
) VALUES
('2025-11-23 北海银滩商铺火灾', 4, 21.951200, 109.281500, 800, 4,
 '["https://rescue.oss/2025/360_silverbeach_fire.jpg"]', 1, '2025-11-23 14:25:00.000000', '北海消防支队+市民多点上报', 'in_progress'),

('2025-11-23 北海市区暴雨内涝', 3, 21.482500, 109.118000, 1500, 3,
 NULL, 1, '2025-11-23 15:10:00.000000', '气象局暴雨橙色预警+市民上报', 'in_progress'),

('2025-11-23 合浦廉州镇房屋坍塌', 5, 21.662300, 109.203500, 300, 5,
 '["https://rescue.oss/2025/360_hezhou_collapse.jpg"]', 1, '2025-11-23 16:05:00.000000', '市民现场视频+住建局确认', 'in_progress');

-- ========================================
-- 5. 灾情事件与上报关联
-- ========================================
INSERT INTO `disaster_event_report` (`event_id`, `report_id`) VALUES
(1, 1),  -- 银滩火灾
(2, 2),  -- 市区内涝
(3, 3);  -- 合浦坍塌

-- ========================================
-- 6. 救援任务
-- ========================================
INSERT INTO `task` (
  `event_id`, `title`, `type`, `priority`, `description`, `status`, `created_by_user_id`
) VALUES
(1, '银滩商铺火灾扑救与人员疏散', 'firefight', 5, '立即赶赴银滩商铺火灾现场，控制火势并疏散周边群众', 'assigned', 1),
(1, '银滩火灾医疗待命',        'medical',   4, '就近医院急救车与医护人员待命，随时接治伤员', 'assigned', 1),
(2, '云南路积水交通疏导与排涝', 'traffic',   3, '协调交警、城管、环卫进行交通管制与抽水作业', 'in_progress', 1),
(3, '合浦廉州镇坍塌救援',       'evacuation',5, '紧急调集大型机械与搜救犬，搜救可能被困人员', 'assigned', 1);

-- ========================================
-- 7. 任务指派
-- ========================================
INSERT INTO `task_assignment` (
  `task_id`, `assignee_type`, `assignee_user_id`, `assignee_team_id`, `role_hint`, `status`, `accepted_at`
) VALUES
(1, 'team',      NULL, 1,       '主战灭火',          'accepted',     '2025-11-23 14:35:00'),
(2, 'team',      NULL, 2,       '医疗后援',          'assigned',     NULL),
(3, 'team',      NULL, 1,       '交通疏导',          'in_progress',  '2025-11-23 15:20:00'),
(4, 'team',      NULL, 2,       '现场搜救',          'accepted',     '2025-11-23 16:20:00'),
(4, 'volunteer', 3,    NULL,     '搜救辅助与后勤',    'accepted',     '2025-11-23 16:25:00');

-- ========================================
-- 8. 指挥指令（语音转文字下发）
-- ========================================
INSERT INTO `command` (
  `task_id`, `target_team_id`, `content`, `status`, `issued_by_user_id`, `issued_at`, `acknowledged_at`
) VALUES
(1, 1, '北海消防海城中队两辆水罐车、一辆举高车立即出动，赶赴银滩大道火灾现场，沿途开警灯警笛！', 'acknowledged', 1, '2025-11-23 14:32:10', '2025-11-23 14:33:05'),
(4, 2, '蓝天救援队携带生命探测仪、破拆工具、搜救犬，40分钟内到达合浦廉州镇解放路坍塌现场，建立现场指挥部', 'acknowledged', 1, '2025-11-23 16:15:30', '2025-11-23 16:17:45');

-- ========================================
-- 9. 通知模板（常用模板）
-- ========================================
INSERT INTO `message_template` (`code`, `channel`, `title`, `content_template`, `enabled`) VALUES
('TASK_ASSIGNED_TEAM',    'platform_notice', '您有新的救援任务', '【突发灾害救援平台】\n任务标题：{{title}}\n灾害地点：{{location}}\n优先级：{{priority}}\n请立即点击查看详情并接领任务！', 1),
('TASK_ASSIGNED_PERSON',  'platform_notice', '您被指派救援任务', '亲爱的{{nickname}}：\n您已被指派参与“{{event_title}}”的{{role_hint}}任务，请尽快赶赴现场！', 1),
('DISASTER_ALERT_NEARBY', 'sms',             '',         '【北海应急】您所在区域发生{{level}}级{{type}}灾害！请迅速远离危险区，注意人身安全！', 1),
('EVENT_VERIFIED',        'announcement',    '灾情已确认',   '【灾情通告】{{title}}\n发生时间：{{time}}\n影响范围：{{radius}}米\n当前状态：{{status}}\n请广大市民不要围观，给救援让出通道！', 1);

-- ========================================
-- 10. 推送策略示例
-- ========================================
INSERT INTO `push_strategy` (`role`, `user_id`, `template_id`, `channel`) VALUES
('admin',        NULL, 1, 'platform_notice'),
('team_member',  NULL, 1, 'platform_notice'),
('volunteer',    NULL, 2, 'platform_notice'),
(NULL,           3,    2, 'platform_notice'),
(NULL,           4,    2, 'platform_notice');

-- ========================================
-- 11. 实际发送的站内信/短信记录示例
-- ========================================
INSERT INTO `message_record` (
  `scene_code`, `channel`, `title`, `content`, `audience_type`, `receiver_user_id`, `status`, `sent_at`, `delivered_at`
) VALUES
('TASK_ASSIGN', 'platform_notice', '您有新的救援任务', 
 '【突发灾害救援平台】\n任务标题：银滩商铺火灾扑救与人员疏散\n灾害地点：北海市银海区银滩大道\n优先级：★★★★★\n请立即点击查看详情并接领任务！',
 'USER', NULL, 'sent', '2025-11-23 14:33:00', '2025-11-23 14:33:05'),

('TASK_ASSIGN', 'platform_notice', '您被指派救援任务', 
 '亲爱的北海小王：\n您已被指派参与“2025-11-23 合浦廉州镇房屋坍塌”的搜救辅助与后勤任务，请尽快赶赴现场！',
 'USER', 3, 'delivered', '2025-11-23 16:22:00', '2025-11-23 16:22:30');