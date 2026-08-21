ALTER TABLE `product`
    ADD COLUMN `purchase_limit` INT NOT NULL DEFAULT 0
    COMMENT '单个小程序账号限购数量(0-不限购)' AFTER `is_multi_spec`,
    ADD COLUMN `support_express` TINYINT NOT NULL DEFAULT 1
    COMMENT '是否支持快递邮寄(0-否,1-是)' AFTER `purchase_limit`,
    ADD COLUMN `support_pickup` TINYINT NOT NULL DEFAULT 1
    COMMENT '是否支持到店自提(0-否,1-是)' AFTER `support_express`;
