-- 补齐管理端店铺设置页面实际维护的资料字段。
ALTER TABLE `merchant`
    ADD COLUMN `logo` VARCHAR(500) DEFAULT NULL COMMENT '店铺Logo' AFTER `phone`,
    ADD COLUMN `email` VARCHAR(100) DEFAULT NULL COMMENT '联系邮箱' AFTER `logo`,
    ADD COLUMN `introduction` VARCHAR(1000) DEFAULT NULL COMMENT '店铺简介' AFTER `email`,
    ADD COLUMN `business_hours` VARCHAR(100) DEFAULT NULL COMMENT '营业时间' AFTER `introduction`;
