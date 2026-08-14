-- uk_enrollment 同时可能被外键 fk_checkin_enrollment 作为支撑索引使用。
-- 必须先建立普通索引，再单独删除旧唯一索引。
ALTER TABLE `check_in`
    ADD KEY `idx_checkin_enrollment` (`enrollment_id`);

-- 签到记录仅限制“有效签到”唯一，允许撤销后重新签到生成新的记录。
ALTER TABLE `check_in`
    DROP INDEX `uk_enrollment`,
    MODIFY COLUMN `latitude` DECIMAL(10, 7) NULL,
    MODIFY COLUMN `longitude` DECIMAL(10, 7) NULL,
    MODIFY COLUMN `distance` DECIMAL(10, 2) NULL,
    ADD COLUMN `active_enrollment_id` BIGINT GENERATED ALWAYS AS
        (CASE WHEN `deleted` = 0 AND `status` = 1 THEN `enrollment_id` ELSE NULL END) STORED,
    ADD UNIQUE KEY `uk_active_enrollment` (`active_enrollment_id`);

-- 同一用户、同一业务来源只允许一条积分流水，避免重复发放或重复冲正。
ALTER TABLE `points_record`
    ADD UNIQUE KEY `uk_points_source` (`user_id`, `source_type`, `source_id`);
