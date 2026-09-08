-- 将独立积分商城合并到普通商品商城（执行前请备份数据库）。
-- 积分与人民币分值按 1:1 抵扣，运费不参与积分抵扣。

ALTER TABLE `product`
    ADD COLUMN `points_payment_mode` TINYINT NOT NULL DEFAULT 0
        COMMENT '积分支付模式(0-仅现金,1-现金+积分,2-仅积分)' AFTER `base_price`,
    ADD COLUMN `max_points_per_item` INT NOT NULL DEFAULT 0
        COMMENT '每件最多抵扣积分；仅积分商品为所需积分' AFTER `points_payment_mode`;

ALTER TABLE `order`
    ADD COLUMN `points_used` INT NOT NULL DEFAULT 0 COMMENT '实际使用积分' AFTER `pay_amount`;

-- 把仍在售的兑换礼品迁移为“仅积分”普通商品。
INSERT INTO `product` (`merchant_id`, `category_id`, `name`, `cover_image`, `images`,
                       `description`, `base_price`, `points_payment_mode`,
                       `max_points_per_item`, `total_stock`, `status`, `is_multi_spec`,
                       `purchase_limit`, `support_express`, `support_pickup`)
SELECT ep.`merchant_id`,
       (SELECT MIN(pc.`id`) FROM `product_category` pc WHERE pc.`merchant_id` = ep.`merchant_id`),
       ep.`name`, ep.`image`, JSON_ARRAY(ep.`image`), ep.`description`, 0,
       2, ep.`points_required`, ep.`stock`, ep.`status`, 0, 0, 1, 1
FROM `exchange_product` ep
WHERE ep.`deleted` = 0;

-- 历史兑换记录建议先归档；确认无需保留后再执行以下两句。
-- DROP TABLE `exchange_record`;
-- DROP TABLE `exchange_product`;
