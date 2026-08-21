ALTER TABLE `points_record`
    ADD COLUMN `expire_time` DATETIME DEFAULT '9999-12-31 23:59:59'
    COMMENT '积分到期时间(9999表示永久有效)' AFTER `balance_after`,
    ADD COLUMN `expired` TINYINT NOT NULL DEFAULT 0
    COMMENT '是否已过期(0-否,1-是)' AFTER `expire_time`;
