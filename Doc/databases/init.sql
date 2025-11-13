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
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间',
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_record_scene_channel` (`scene_code`, `channel`),
  KEY `idx_record_status_sent` (`status`, `sent_at`),
  KEY `idx_record_receiver_user` (`receiver_user_id`),
  CONSTRAINT `fk_record_user` FOREIGN KEY (`receiver_user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知记录表（日志）';
