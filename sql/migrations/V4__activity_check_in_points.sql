ALTER TABLE `activity`
    ADD COLUMN `check_in_points` INT NOT NULL DEFAULT 0 COMMENT '用户签到成功后获得的积分' AFTER `fee`;
