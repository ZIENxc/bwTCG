-- 商城订单切换聚合支付后，渠道流水号最大长度扩展至 64。
ALTER TABLE `order`
    MODIFY COLUMN `transaction_id` VARCHAR(64) DEFAULT NULL COMMENT '支付渠道交易号';
