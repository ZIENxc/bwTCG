-- 为已有数据库补充兑换单号和幂等请求号。
ALTER TABLE `exchange_record`
    ADD COLUMN `exchange_no` VARCHAR(40) NULL COMMENT '兑换单号' AFTER `id`,
    ADD COLUMN `request_no` VARCHAR(64) NULL COMMENT '客户端请求号' AFTER `exchange_no`;

UPDATE `exchange_record`
SET `exchange_no` = CONCAT('EX', `id`),
    `request_no` = CONCAT('legacy-', `id`)
WHERE `exchange_no` IS NULL OR `request_no` IS NULL;

ALTER TABLE `exchange_record`
    MODIFY COLUMN `exchange_no` VARCHAR(40) NOT NULL COMMENT '兑换单号',
    MODIFY COLUMN `request_no` VARCHAR(64) NOT NULL COMMENT '客户端请求号',
    ADD UNIQUE KEY `uk_exchange_no` (`exchange_no`),
    ADD UNIQUE KEY `uk_user_request_no` (`user_id`, `request_no`);
