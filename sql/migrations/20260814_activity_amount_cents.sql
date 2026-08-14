-- 当前接口历史上已经按“分”写入 fee/payment_amount，因此迁移只取整并改名，不能再乘100。
ALTER TABLE `activity`
    CHANGE COLUMN `fee` `fee_cents` BIGINT NOT NULL DEFAULT 0 COMMENT '报名费，单位：分';

ALTER TABLE `enrollment`
    CHANGE COLUMN `payment_amount` `payment_amount_cents` BIGINT NOT NULL DEFAULT 0 COMMENT '支付金额，单位：分';

-- 如数据库仍保留 init.sql 的旧演示数据，可按实际业务含义人工将 50/100 修正为 5000/10000。
