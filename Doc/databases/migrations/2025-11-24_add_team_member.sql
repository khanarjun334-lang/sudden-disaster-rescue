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

INSERT INTO `team_member` (`team_id`,`user_id`,`role`,`status`)
SELECT t.id, 2, '队长', 'active' FROM `team` t WHERE t.code='BH-FIRE-01';
INSERT INTO `team_member` (`team_id`,`user_id`,`role`,`status`)
SELECT t.id, 3, '队员', 'active' FROM `team` t WHERE t.code='BH-FIRE-01';

INSERT INTO `team_member` (`team_id`,`user_id`,`role`,`status`)
SELECT t.id, 6, '队长', 'active' FROM `team` t WHERE t.code='BH-BLUE-01';
INSERT INTO `team_member` (`team_id`,`user_id`,`role`,`status`)
SELECT t.id, 4, '队员', 'active' FROM `team` t WHERE t.code='BH-BLUE-01';
