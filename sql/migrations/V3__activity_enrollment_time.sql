ALTER TABLE `activity`
    ADD COLUMN `enroll_start_time` DATETIME DEFAULT NULL COMMENT '报名开始时间' AFTER `format`,
    ADD COLUMN `enroll_end_time` DATETIME DEFAULT NULL COMMENT '报名结束时间' AFTER `enroll_start_time`;

UPDATE `activity`
SET enroll_start_time = COALESCE(enroll_start_time, create_time),
    enroll_end_time = COALESCE(enroll_end_time, start_time);
