-- MySQL 8.x，字段含中文注释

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

-- 测试数据插入脚本
-- =========================
-- 插入用户数据（基础表，创建3个用户：普通用户、志愿者、管理员）
-- =========================
INSERT INTO `user` (`id`, `username`, `nickname`, `phone`, `email`, `avatar_url`, `password_hash`, `user_type`, `status`, `created_at`, `updated_at`) VALUES
(1, 'admin_user', '管理员小王', '13800138000', 'admin@example.com', 'https://example.com/avatar/admin.jpg', 'hashed_password_123456', 'admin', 'active', '2025-11-01 10:00:00.000000', '2025-11-01 10:00:00.000000'),
(2, 'volunteer_li', '志愿者小李', '13900139000', 'li@example.com', 'https://example.com/avatar/li.jpg', 'hashed_password_abcdef', 'volunteer', 'active', '2025-11-02 11:00:00.000000', '2025-11-02 11:00:00.000000'),
(3, 'user_zhang', '普通用户小张', '13700137000', 'zhang@example.com', 'https://example.com/avatar/zhang.jpg', 'hashed_password_789012', 'user', 'active', '2025-11-03 12:00:00.000000', '2025-11-03 12:00:00.000000');

-- =========================
-- 插入OAuth账户数据（关联用户ID=2）
-- =========================
INSERT INTO `oauth_account` (`id`, `user_id`, `provider`, `open_id`, `union_id`, `session_key`, `created_at`, `updated_at`) VALUES
(1, 2, 'WECHAT_MP', 'oabc123def456ghi789', 'union_abc123def456', 'session_key_abc123', '2025-11-02 11:05:00.000000', '2025-11-02 11:05:00.000000');

-- =========================
-- 插入灾情详情数据（关联verified_by_user_id=1）
-- =========================
INSERT INTO `disaster_event` (`id`, `title`, `ai_level`, `center_latitude`, `center_longitude`, `alert_radius_m`, `intensity`, `media_merged_urls`, `verified_by_user_id`, `verified_at`, `verify_source`, `status`, `created_at`, `updated_at`) VALUES
(1, '北京市朝阳区突发山火事件', 4, 39.904211, 116.407395, 5000, 4, '["https://example.com/media/360_fire1.jpg", "https://example.com/media/video_fire.mp4"]', 1, '2025-11-10 14:00:00.000000', '新华网API', 'open', '2025-11-10 13:00:00.000000', '2025-11-10 14:00:00.000000');

-- =========================
-- 插入灾情上报数据（关联reporter_user_id=2和3）
-- =========================
INSERT INTO `disaster_report` (`id`, `reporter_user_id`, `template_code`, `title`, `description`, `level`, `latitude`, `longitude`, `address`, `media_urls`, `status`, `created_at`, `updated_at`) VALUES
(1, 2, 'fire_template', '朝阳区森林火灾上报', '发现大面积山林起火，烟雾弥漫，需紧急救援。现场温度高，风向西北。', 4, 39.904211, 116.407395, '北京市朝阳区黑庄路附近森林公园', '["https://example.com/media/report_fire1.jpg", "https://example.com/media/report_fire2.mp4"]', 'verified', '2025-11-10 13:05:00.000000', '2025-11-10 13:30:00.000000'),
(2, 3, 'flood_template', '朝阳区洪水积水上报', '暴雨导致街道积水严重，车辆无法通行，多处路面积水深度超过50cm。', 3, 39.915000, 116.420000, '北京市朝阳区三里屯路', '["https://example.com/media/report_flood1.jpg"]', 'pending', '2025-11-11 15:00:00.000000', '2025-11-11 15:00:00.000000');

-- =========================
-- 插入灾情详情-上报映射数据（关联event_id=1, report_id=1）
-- =========================
INSERT INTO `disaster_event_report` (`id`, `event_id`, `report_id`, `created_at`) VALUES
(1, 1, 1, '2025-11-10 13:30:00.000000');

-- =========================
-- 插入队伍数据（关联leader_user_id=2）
-- =========================
INSERT INTO `team` (`id`, `code`, `name`, `leader_user_id`, `status`, `created_at`) VALUES
(1, 'team_fire001', '朝阳消防救援队', 2, 'active', '2025-11-01 09:00:00.000000');

-- =========================
-- 插入任务数据（关联event_id=1, created_by_user_id=1）
-- =========================
INSERT INTO `task` (`id`, `event_id`, `title`, `type`, `priority`, `description`, `status`, `created_by_user_id`, `created_at`, `updated_at`) VALUES
(1, 1, '山火现场疏散引导', 'evacuation', 1, '立即组织周边居民疏散至安全区，提供疏散路线指导。', 'assigned', 1, '2025-11-10 14:05:00.000000', '2025-11-10 14:10:00.000000');

-- =========================
-- 插入任务指派数据（关联task_id=1, assignee_user_id=3, assignee_team_id=1）
-- =========================
INSERT INTO `task_assignment` (`id`, `task_id`, `assignee_type`, `assignee_user_id`, `assignee_team_id`, `role_hint`, `status`, `accepted_at`, `started_at`, `finished_at`, `created_at`) VALUES
(1, 1, 'team', NULL, 1, '消防疏散', 'accepted', '2025-11-10 14:15:00.000000', '2025-11-10 14:20:00.000000', NULL, '2025-11-10 14:10:00.000000'),
(2, 1, 'user', 3, NULL, '辅助引导', 'in_progress', NULL, '2025-11-10 14:25:00.000000', NULL, '2025-11-10 14:20:00.000000');

-- =========================
-- 插入指令数据（关联task_id=1, target_user_id=3, target_team_id=1, issued_by_user_id=1）
-- =========================
INSERT INTO `command` (`id`, `task_id`, `target_user_id`, `target_team_id`, `content`, `status`, `issued_by_user_id`, `issued_at`, `acknowledged_at`, `completed_at`) VALUES
(1, 1, 3, NULL, '立即前往黑庄路入口，引导居民向南疏散，避免逆风方向。', 'acknowledged', 1, '2025-11-10 14:30:00.000000', '2025-11-10 14:35:00.000000', NULL),
(2, 1, NULL, 1, '队伍主力出动，使用灭火设备控制火势，优先保护周边建筑。', 'issued', 1, '2025-11-10 14:40:00.000000', NULL, NULL);

-- =========================
-- 插入消息模板数据
-- =========================
INSERT INTO `message_template` (`id`, `code`, `channel`, `title`, `content_template`, `enabled`, `created_at`, `updated_at`) VALUES
(1, 'disaster_alert', 'sms', '突发灾情警报', '亲爱的{username}，{title}已发生，位置：{address}。请注意安全，如需帮助拨打{hotline}。', 1, '2025-11-01 08:00:00.000000', '2025-11-01 08:00:00.000000'),
(2, 'task_assigned', 'platform_notice', '新任务指派', '您已被指派任务：{title}，类型：{type}，请尽快确认。详情见APP。', 1, '2025-11-01 08:30:00.000000', '2025-11-01 08:30:00.000000');

-- =========================
-- 插入推送策略数据（关联user_id=2和3, template_id=1和2）
-- =========================
INSERT INTO `push_strategy` (`id`, `role`, `user_id`, `template_id`, `channel`, `created_at`, `updated_at`) VALUES
(1, 'volunteer', 2, 1, 'sms', '2025-11-01 09:00:00.000000', '2025-11-01 09:00:00.000000'),
(2, NULL, 3, 2, 'platform_notice', '2025-11-01 09:30:00.000000', '2025-11-01 09:30:00.000000');

-- =========================
-- 插入消息记录数据（关联receiver_user_id=2和3）
-- =========================
INSERT INTO `message_record` (`id`, `scene_code`, `channel`, `title`, `content`, `audience_type`, `receiver_user_id`, `status`, `trace_id`, `sent_at`, `delivered_at`, `is_deleted`, `created_at`, `updated_at`) VALUES
(1, 'disaster_report_verified', 'sms', '突发灾情警报', '亲爱的志愿者小李，北京市朝阳区突发山火事件已发生，位置：北京市朝阳区黑庄路附近森林公园。请注意安全，如需帮助拨打110。', 'USER', 2, 'delivered', 'trace_abc123_20251110', '2025-11-10 13:35:00.000000', '2025-11-10 13:36:00.000000', 0, '2025-11-10 13:30:00.000000', '2025-11-10 13:36:00.000000'),
(2, 'task_assignment_created', 'platform_notice', '新任务指派', '您已被指派任务：山火现场疏散引导，类型：evacuation，请尽快确认。详情见APP。', 'USER', 3, 'sent', 'trace_def456_20251110', '2025-11-10 14:12:00.000000', NULL, 0, '2025-11-10 14:10:00.000000', '2025-11-10 14:12:00.000000');