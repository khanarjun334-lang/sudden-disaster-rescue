
-- ========================================
-- 测试数据
-- ========================================

-- 1. 用户表(含管理员、志愿者、救援队员)
INSERT INTO `user` (`id`, `username`, `nickname`, `phone`, `email`, `password_hash`, `user_type`, `status`) VALUES
(1,  'admin',        '总指挥官',      '13800000001', 'admin@rescue.cn',   'pbkdf2:sha256:600000$xxx$yyy', 'admin',        'active'),
(2,  'leader001',    '李队长',        '13807791234', 'li@beihairescue.com', 'pbkdf2:sha256:600000$xxx$yyy', 'team_member', 'active'),
(3,  'volunteer001', '北海小王',      '13907795678', NULL,                'pbkdf2:sha256:600000$xxx$yyy', 'volunteer',   'active'),
(4,  'volunteer002', '阿珊',          '17707798888', NULL,                'pbkdf2:sha256:600000$xxx$yyy', 'volunteer',   'active'),
(5,  'user001',      '北海市民张先生','15507792345', NULL,                'pbkdf2:sha256:600000$xxx$yyy', 'user',        'active'),
(6,  'team002',      '王副队长',      '13607791111', NULL,                'pbkdf2:sha256:600000$xxx$yyy', 'team_member', 'active');

-- 2. 救援队伍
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

-- 3. 灾情上报(市民/志愿者上报) - 坐标全部为真实北海市坐标(GCJ-02)
INSERT INTO `disaster_report` (
  `reporter_user_id`, `template_code`, `title`, `description`, `level`, 
  `latitude`, `longitude`, `address`, 
  `media_urls`, `status`
) VALUES
(5, 'fire', '北海银滩附近商铺起火', '银滩一商业街后巷电线起火,已有明火和浓烟,请迅速救援!', 4,
 21.951256, 109.281456, '广西北海市银海区银滩镇银滩大道商业街后巷',
 '["https://rescue.oss/2025/fire_silverbeach_1.jpg","https://rescue.oss/2025/fire_silverbeach_video.mp4"]', 'verified'),

(3, 'flood', '海城区云南路积水严重', '暴雨后云南路与北部湾路交汇处积水超1米,多辆车被困', 3,
 21.482345, 109.117890, '广西北海市海城区云南路与北部湾中路交叉口',
 '["https://rescue.oss/2025/flood_yunnanlu_1.jpg","https://rescue.oss/2025/flood_yunnanlu_2.jpg"]', 'verified'),

(4, 'collapse', '合浦县廉州镇老楼坍塌', '廉州镇解放路一栋80年代老楼部分坍塌,可能有人被困', 5,
 21.662345, 109.203456, '广西北海市合浦县廉州镇解放路128号',
 '["https://rescue.oss/2025/collapse_lian_zhou.jpg"]', 'verified');

-- 4. 灾情聚合事件(AI+人工验证后生成)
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

-- 5. 灾情事件与上报关联
INSERT INTO `disaster_event_report` (`event_id`, `report_id`) VALUES
(1, 1),  -- 银滩火灾
(2, 2),  -- 市区内涝
(3, 3);  -- 合浦坍塌

-- 6. 救援任务
INSERT INTO `task` (
  `event_id`, `title`, `type`, `priority`, `description`, `status`, `created_by_user_id`
) VALUES
(1, '银滩商铺火灾扑救与人员疏散', 'firefight', 5, '立即赶赴银滩商铺火灾现场,控制火势并疏散周边群众', 'assigned', 1),
(1, '银滩火灾医疗待命',        'medical',   4, '就近医院急救车与医护人员待命,随时接治伤员', 'assigned', 1),
(2, '云南路积水交通疏导与排涝', 'traffic',   3, '协调交警、城管、环卫进行交通管制与抽水作业', 'in_progress', 1),
(3, '合浦廉州镇坍塌救援',       'evacuation',5, '紧急调集大型机械与搜救犬,搜救可能被困人员', 'assigned', 1);

-- 7. 任务指派
INSERT INTO `task_assignment` (
  `task_id`, `assignee_type`, `assignee_user_id`, `assignee_team_id`, `role_hint`, `status`, `accepted_at`
) VALUES
(1, 'team',      NULL, 1,       '主战灭火',          'accepted',     '2025-11-23 14:35:00'),
(2, 'team',      NULL, 2,       '医疗后援',          'assigned',     NULL),
(3, 'team',      NULL, 1,       '交通疏导',          'in_progress',  '2025-11-23 15:20:00'),
(4, 'team',      NULL, 2,       '现场搜救',          'accepted',     '2025-11-23 16:20:00'),
(4, 'volunteer', 3,    NULL,     '搜救辅助与后勤',    'accepted',     '2025-11-23 16:25:00');

-- 8. 通知模板(常用模板)
INSERT INTO `message_template` (`code`, `channel`, `title`, `content_template`, `enabled`) VALUES
('TASK_ASSIGNED_TEAM',    'platform_notice', '您有新的救援任务', '【突发灾害救援平台】\n任务标题:{{title}}\n灾害地点:{{location}}\n优先级:{{priority}}\n请立即点击查看详情并接领任务!', 1),
('TASK_ASSIGNED_PERSON',  'platform_notice', '您被指派救援任务', '亲爱的{{nickname}}:\n您已被指派参与"{{event_title}}"的{{role_hint}}任务,请尽快赶赴现场!', 1),
('EVENT_VERIFIED',        'announcement',    '灾情已确认',   '【灾情通告】{{title}}\n发生时间:{{time}}\n影响范围:{{radius}}米\n当前状态:{{status}}\n请广大市民不要围观,给救援让出通道!', 1);

-- 9. 推送策略示例
INSERT INTO `push_strategy` (`role`, `user_id`, `template_id`, `channel`) VALUES
('admin',        NULL, 1, 'platform_notice'),
('team_member',  NULL, 1, 'platform_notice'),
('volunteer',    NULL, 2, 'platform_notice'),
(NULL,           3,    2, 'platform_notice'),
(NULL,           4,    2, 'platform_notice');

-- 10. 实际发送的站内信记录示例
INSERT INTO `message_record` (
  `scene_code`, `channel`, `title`, `content`, `audience_type`, `receiver_user_id`, `status`, `sent_at`, `delivered_at`
) VALUES
('TASK_ASSIGN', 'platform_notice', '您有新的救援任务', 
 '【突发灾害救援平台】\n任务标题:银滩商铺火灾扑救与人员疏散\n灾害地点:北海市银海区银滩大道\n优先级:★★★★★\n请立即点击查看详情并接领任务!',
 'USER', NULL, 'sent', '2025-11-23 14:33:00', '2025-11-23 14:33:05'),

('TASK_ASSIGN', 'platform_notice', '您被指派救援任务', 
 '亲爱的北海小王:\n您已被指派参与"2025-11-23 合浦廉州镇房屋坍塌"的搜救辅助与后勤任务,请尽快赶赴现场!',
 'USER', 3, 'delivered', '2025-11-23 16:22:00', '2025-11-23 16:22:30');