-- Run this migration only when the existing activity table has no type column.
ALTER TABLE `activity`
    ADD COLUMN `type` TINYINT NOT NULL DEFAULT 1
    COMMENT '活动类型(1-赛事活动,2-抽奖活动)' AFTER `merchant_id`;
