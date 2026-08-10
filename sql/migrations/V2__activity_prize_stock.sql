-- Existing database upgrade: isolate lottery prize inventory by activity.
ALTER TABLE `activity_prize`
    ADD COLUMN `stock` INT NOT NULL DEFAULT 0 COMMENT '本活动可用奖品库存' AFTER `prize_id`;

UPDATE `activity_prize` ap
INNER JOIN `lottery_prize` p ON p.id = ap.prize_id
SET ap.stock = p.stock
WHERE ap.deleted = 0;

DELETE duplicate_row
FROM `activity_prize` duplicate_row
INNER JOIN `activity_prize` keep_row
    ON duplicate_row.activity_id = keep_row.activity_id
    AND duplicate_row.prize_id = keep_row.prize_id
    AND duplicate_row.id > keep_row.id;

ALTER TABLE `activity_prize`
    ADD UNIQUE KEY `uk_activity_prize` (`activity_id`, `prize_id`);
