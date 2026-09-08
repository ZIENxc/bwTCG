-- ============================================================
-- TCG集换式卡牌店小程序 - 数据库初始化脚本
-- 数据库: MySQL 8.0+
-- 字符集: utf8mb4
-- ============================================================

CREATE DATABASE IF NOT EXISTS tcg_card_shop
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE tcg_card_shop;

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- 1. 商家表 (单商家配置)
-- ============================================================
DROP TABLE IF EXISTS `merchant`;
CREATE TABLE `merchant` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `name`          VARCHAR(100)    NOT NULL                 COMMENT '店铺名称',
    `address`       VARCHAR(500)    NOT NULL                 COMMENT '店铺地址',
    `latitude`      DECIMAL(10, 7)  NOT NULL                 COMMENT '纬度',
    `longitude`     DECIMAL(10, 7)  NOT NULL                 COMMENT '经度',
    `phone`         VARCHAR(20)     DEFAULT NULL             COMMENT '联系电话',
    `logo`          VARCHAR(500)    DEFAULT NULL             COMMENT '店铺Logo',
    `email`         VARCHAR(100)    DEFAULT NULL             COMMENT '联系邮箱',
    `introduction`  VARCHAR(1000)   DEFAULT NULL             COMMENT '店铺简介',
    `business_hours` VARCHAR(100)   DEFAULT NULL             COMMENT '营业时间',
    `username`      VARCHAR(50)     NOT NULL                 COMMENT '登录账号',
    `password`      VARCHAR(200)    NOT NULL                 COMMENT '登录密码(BCrypt加密)',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除(0-未删除,1-已删除)',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商家表';

-- ============================================================
-- 2. 用户表
-- ============================================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `openid`        VARCHAR(100)    NOT NULL                 COMMENT '微信openid',
    `nickname`      VARCHAR(100)    DEFAULT NULL             COMMENT '昵称',
    `avatar_url`    VARCHAR(500)    DEFAULT NULL             COMMENT '头像URL',
    `phone`         VARCHAR(20)     DEFAULT NULL             COMMENT '手机号',
    `total_points`  INT             NOT NULL DEFAULT 0       COMMENT '累计积分',
    `available_points` INT          NOT NULL DEFAULT 0       COMMENT '可用积分',
    `status`        TINYINT         NOT NULL DEFAULT 1       COMMENT '状态(0-禁用,1-正常)',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除(0-未删除,1-已删除)',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_openid` (`openid`),
    KEY `idx_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ============================================================
-- 3. 用户收货地址表
-- ============================================================
DROP TABLE IF EXISTS `user_address`;
CREATE TABLE `user_address` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `user_id`       BIGINT          NOT NULL                 COMMENT '用户ID',
    `receiver_name` VARCHAR(50)     NOT NULL                 COMMENT '收货人姓名',
    `receiver_phone` VARCHAR(20)    NOT NULL                 COMMENT '收货人电话',
    `province`      VARCHAR(50)     NOT NULL                 COMMENT '省份',
    `city`          VARCHAR(50)     NOT NULL                 COMMENT '城市',
    `district`      VARCHAR(50)     NOT NULL                 COMMENT '区县',
    `detail_address` VARCHAR(200)   NOT NULL                 COMMENT '详细地址',
    `is_default`    TINYINT         NOT NULL DEFAULT 0       COMMENT '是否默认地址(0-否,1-是)',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除(0-未删除,1-已删除)',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    CONSTRAINT `fk_address_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户收货地址表';

-- ============================================================
-- 4. 活动表
-- ============================================================
DROP TABLE IF EXISTS `activity`;
CREATE TABLE `activity` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `merchant_id`   BIGINT          NOT NULL                 COMMENT '商家ID',
    `type`          TINYINT         NOT NULL DEFAULT 1       COMMENT '活动类型(1-赛事活动,2-抽奖活动)',
    `title`         VARCHAR(200)    NOT NULL                 COMMENT '活动标题',
    `description`   TEXT            DEFAULT NULL             COMMENT '活动描述',
    `format`        TINYINT         NOT NULL                 COMMENT '赛制(1-瑞士制,2-淘汰赛,3-混合赛制)',
    `enroll_start_time` DATETIME    DEFAULT NULL             COMMENT '报名开始时间',
    `enroll_end_time` DATETIME      DEFAULT NULL             COMMENT '报名结束时间',
    `start_time`    DATETIME        NOT NULL                 COMMENT '活动开始时间',
    `end_time`      DATETIME        NOT NULL                 COMMENT '活动结束时间',
    `address`       VARCHAR(500)    NOT NULL                 COMMENT '活动地点',
    `latitude`      DECIMAL(10, 7)  NOT NULL                 COMMENT '纬度(用于签到校验)',
    `longitude`     DECIMAL(10, 7)  NOT NULL                 COMMENT '经度(用于签到校验)',
    `max_participants` INT          NOT NULL DEFAULT 0       COMMENT '最大参与人数(0-不限)',
    `current_participants` INT      NOT NULL DEFAULT 0       COMMENT '当前报名人数',
    `fee_cents`     BIGINT          NOT NULL DEFAULT 0       COMMENT '报名费，单位：分(0表示免费活动)',
    `check_in_points` INT           NOT NULL DEFAULT 0       COMMENT '用户签到成功后获得的积分',
    `count_for_lottery` TINYINT     NOT NULL DEFAULT 1       COMMENT '是否计入抽选参赛次数(0-否,1-是)',
    `prize_info`    TEXT            DEFAULT NULL             COMMENT '奖品信息',
    `required_match_count` INT      NOT NULL DEFAULT 0       COMMENT '抽奖所需最低比赛场次(0表示不限制)',
    `lottery_drawn`        TINYINT  NOT NULL DEFAULT 0       COMMENT '是否已开奖(0-未开奖,1-已开奖)',
    `draw_time`            DATETIME DEFAULT NULL             COMMENT '开奖时间',
    `status`        TINYINT         NOT NULL DEFAULT 1       COMMENT '状态(0-已取消,1-报名中,2-进行中,3-已结束)',
    `cover_image`   VARCHAR(500)    DEFAULT NULL             COMMENT '封面图URL',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除(0-未删除,1-已删除)',
    PRIMARY KEY (`id`),
    KEY `idx_start_time` (`start_time`),
    KEY `idx_status` (`status`),
    KEY `idx_merchant_id` (`merchant_id`),
    CONSTRAINT `fk_activity_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='活动表';

-- ============================================================
-- 5. 报名表
-- ============================================================
DROP TABLE IF EXISTS `enrollment`;
CREATE TABLE `enrollment` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `activity_id`   BIGINT          NOT NULL                 COMMENT '活动ID',
    `user_id`       BIGINT          NOT NULL                 COMMENT '用户ID',
    `payment_amount_cents` BIGINT    NOT NULL DEFAULT 0       COMMENT '支付金额，单位：分',
    `payment_status` TINYINT         NOT NULL DEFAULT 0       COMMENT '支付状态(0-未支付,1-已支付,2-已退款)',
    `enrollment_status` TINYINT      NOT NULL DEFAULT 1       COMMENT '报名状态(0-已取消,1-已报名,2-已签到)',
    `order_no`      VARCHAR(50)     DEFAULT NULL             COMMENT '微信支付订单号',
    `transaction_id` VARCHAR(50)    DEFAULT NULL             COMMENT '微信交易号',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除(0-未删除,1-已删除)',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_activity_user` (`activity_id`, `user_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_activity_id` (`activity_id`),
    CONSTRAINT `fk_enrollment_activity` FOREIGN KEY (`activity_id`) REFERENCES `activity` (`id`),
    CONSTRAINT `fk_enrollment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='报名表';

-- ============================================================
-- 6. 签到记录表
-- ============================================================
DROP TABLE IF EXISTS `check_in`;
CREATE TABLE `check_in` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `enrollment_id` BIGINT          NOT NULL                 COMMENT '报名ID',
    `user_id`       BIGINT          NOT NULL                 COMMENT '用户ID',
    `activity_id`   BIGINT          NOT NULL                 COMMENT '活动ID',
    `checkin_type`  TINYINT         NOT NULL DEFAULT 1       COMMENT '签到方式(1-扫码,2-手动)',
    `latitude`      DECIMAL(10, 7)  DEFAULT NULL             COMMENT '签到时用户纬度',
    `longitude`     DECIMAL(10, 7)  DEFAULT NULL             COMMENT '签到时用户经度',
    `distance`      DECIMAL(10, 2)  DEFAULT NULL             COMMENT '距店铺距离(米)',
    `status`        TINYINT         NOT NULL DEFAULT 1       COMMENT '状态(0-签到失败,1-签到成功)',
    `remark`        VARCHAR(500)    DEFAULT NULL             COMMENT '备注',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除(0-未删除,1-已删除)',
    PRIMARY KEY (`id`),
    `active_enrollment_id` BIGINT GENERATED ALWAYS AS
        (CASE WHEN `deleted` = 0 AND `status` = 1 THEN `enrollment_id` ELSE NULL END) STORED,
    UNIQUE KEY `uk_active_enrollment` (`active_enrollment_id`),
    KEY `idx_checkin_enrollment` (`enrollment_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_activity_id` (`activity_id`),
    CONSTRAINT `fk_checkin_enrollment` FOREIGN KEY (`enrollment_id`) REFERENCES `enrollment` (`id`),
    CONSTRAINT `fk_checkin_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_checkin_activity` FOREIGN KEY (`activity_id`) REFERENCES `activity` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='签到记录表';

-- ============================================================
-- 7. 战绩记录表
-- ============================================================
DROP TABLE IF EXISTS `match_record`;
CREATE TABLE `match_record` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `activity_id`   BIGINT          NOT NULL                 COMMENT '活动ID',
    `user_id`       BIGINT          NOT NULL                 COMMENT '用户ID',
    `rank`          INT             NOT NULL                 COMMENT '最终排名',
    `win_count`     INT             NOT NULL DEFAULT 0       COMMENT '胜场数',
    `lose_count`    INT             NOT NULL DEFAULT 0       COMMENT '败场数',
    `points_earned` INT             NOT NULL DEFAULT 0       COMMENT '获得积分',
    `remark`        VARCHAR(500)    DEFAULT NULL             COMMENT '备注',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除(0-未删除,1-已删除)',
    PRIMARY KEY (`id`),
    KEY `idx_activity_id` (`activity_id`),
    KEY `idx_user_id` (`user_id`),
    CONSTRAINT `fk_match_activity` FOREIGN KEY (`activity_id`) REFERENCES `activity` (`id`),
    CONSTRAINT `fk_match_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='战绩记录表';

-- ============================================================
-- 8. 积分记录表
-- ============================================================
DROP TABLE IF EXISTS `points_record`;
CREATE TABLE `points_record` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `user_id`       BIGINT          NOT NULL                 COMMENT '用户ID',
    `points`        INT             NOT NULL                 COMMENT '积分变动值(正为获取,负为消耗)',
    `source_type`   TINYINT         NOT NULL                 COMMENT '来源类型(1-报名,2-签到,3-参赛,4-获胜,5-兑换,6-管理员调整,7-签到撤销)',
    `source_id`     BIGINT          DEFAULT NULL             COMMENT '来源关联ID',
    `description`   VARCHAR(200)    DEFAULT NULL             COMMENT '描述',
    `balance_after` INT             NOT NULL                 COMMENT '变动后余额',
    `expire_time`   DATETIME        DEFAULT '9999-12-31 23:59:59' COMMENT '积分到期时间(9999表示永久有效)',
    `expired`       TINYINT         NOT NULL DEFAULT 0       COMMENT '是否已过期(0-否,1-是)',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除(0-未删除,1-已删除)',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_points_source` (`user_id`, `source_type`, `source_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`),
    CONSTRAINT `fk_points_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='积分记录表';

-- ============================================================
-- 9. 积分规则表
-- ============================================================
DROP TABLE IF EXISTS `points_rule`;
CREATE TABLE `points_rule` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `merchant_id`   BIGINT          NOT NULL                 COMMENT '商家ID',
    `rule_name`     VARCHAR(100)    NOT NULL                 COMMENT '规则名称',
    `source_type`   TINYINT         NOT NULL                 COMMENT '来源类型(1-报名,2-签到,3-参赛,4-获胜)',
    `points`        INT             NOT NULL                 COMMENT '积分值',
    `daily_limit`   INT             NOT NULL DEFAULT 100     COMMENT '每日积分上限',
    `status`        TINYINT         NOT NULL DEFAULT 1       COMMENT '状态(0-禁用,1-启用)',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除(0-未删除,1-已删除)',
    PRIMARY KEY (`id`),
    KEY `idx_merchant_id` (`merchant_id`),
    CONSTRAINT `fk_points_rule_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='积分规则表';

-- ============================================================
-- 10. 商品分类表
-- ============================================================
DROP TABLE IF EXISTS `product_category`;
CREATE TABLE `product_category` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `merchant_id`   BIGINT          NOT NULL                 COMMENT '商家ID',
    `name`          VARCHAR(50)     NOT NULL                 COMMENT '分类名称',
    `sort_order`    INT             NOT NULL DEFAULT 0       COMMENT '排序号',
    `status`        TINYINT         NOT NULL DEFAULT 1       COMMENT '状态(0-禁用,1-启用)',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除(0-未删除,1-已删除)',
    PRIMARY KEY (`id`),
    KEY `idx_merchant_id` (`merchant_id`),
    CONSTRAINT `fk_category_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品分类表';

-- ============================================================
-- 11. 商品表
-- ============================================================
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `merchant_id`   BIGINT          NOT NULL                 COMMENT '商家ID',
    `category_id`   BIGINT          NOT NULL                 COMMENT '分类ID',
    `name`          VARCHAR(200)    NOT NULL                 COMMENT '商品名称',
    `cover_image`   VARCHAR(500)    DEFAULT NULL             COMMENT '封面图URL',
    `images`        TEXT            DEFAULT NULL             COMMENT '商品图片(JSON数组,最多6张)',
    `description`   TEXT            DEFAULT NULL             COMMENT '商品描述',
    `base_price`    DECIMAL(10, 2)  NOT NULL DEFAULT 0.00    COMMENT '基础价格',
    `points_payment_mode` TINYINT   NOT NULL DEFAULT 0       COMMENT '积分支付模式(0-仅现金,1-现金+积分,2-仅积分)',
    `max_points_per_item` INT       NOT NULL DEFAULT 0       COMMENT '每件最多抵扣积分；仅积分商品为所需积分',
    `total_stock`   INT             NOT NULL DEFAULT 0       COMMENT '总库存(所有规格合计)',
    `status`        TINYINT         NOT NULL DEFAULT 1       COMMENT '状态(0-下架,1-上架)',
    `is_multi_spec` TINYINT         NOT NULL DEFAULT 0       COMMENT '是否多规格(0-否,1-是)',
    `purchase_limit` INT            NOT NULL DEFAULT 0       COMMENT '单个小程序账号限购数量(0-不限购)',
    `support_express` TINYINT       NOT NULL DEFAULT 1       COMMENT '是否支持快递邮寄(0-否,1-是)',
    `support_pickup` TINYINT        NOT NULL DEFAULT 1       COMMENT '是否支持到店自提(0-否,1-是)',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除(0-未删除,1-已删除)',
    PRIMARY KEY (`id`),
    KEY `idx_merchant_id` (`merchant_id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_status` (`status`),
    CONSTRAINT `fk_product_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`),
    CONSTRAINT `fk_product_category` FOREIGN KEY (`category_id`) REFERENCES `product_category` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

-- ============================================================
-- 12. 商品规格表
-- ============================================================
DROP TABLE IF EXISTS `product_spec`;
CREATE TABLE `product_spec` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `product_id`    BIGINT          NOT NULL                 COMMENT '商品ID',
    `spec_name`     VARCHAR(100)    NOT NULL                 COMMENT '规格名称(如:版本A、颜色-红色)',
    `price`         DECIMAL(10, 2)  NOT NULL                 COMMENT '规格价格',
    `stock`         INT             NOT NULL DEFAULT 0       COMMENT '规格库存',
    `sku_code`      VARCHAR(100)    DEFAULT NULL             COMMENT 'SKU编码',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除(0-未删除,1-已删除)',
    PRIMARY KEY (`id`),
    KEY `idx_product_id` (`product_id`),
    CONSTRAINT `fk_spec_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品规格表';

-- ============================================================
-- 13. 购物车表
-- ============================================================
DROP TABLE IF EXISTS `cart_item`;
CREATE TABLE `cart_item` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `user_id`       BIGINT          NOT NULL                 COMMENT '用户ID',
    `product_id`    BIGINT          NOT NULL                 COMMENT '商品ID',
    `spec_id`       BIGINT          DEFAULT NULL             COMMENT '规格ID',
    `quantity`      INT             NOT NULL DEFAULT 1       COMMENT '数量',
    `selected`      TINYINT         NOT NULL DEFAULT 1       COMMENT '是否选中(0-否,1-是)',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除(0-未删除,1-已删除)',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_product_id` (`product_id`),
    CONSTRAINT `fk_cart_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_cart_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车表';

-- ============================================================
-- 14. 订单表
-- ============================================================
DROP TABLE IF EXISTS `payment_record`;
DROP TABLE IF EXISTS `order`;
CREATE TABLE `order` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `order_no`      VARCHAR(50)     NOT NULL                 COMMENT '订单号',
    `user_id`       BIGINT          NOT NULL                 COMMENT '用户ID',
    `merchant_id`   BIGINT          NOT NULL                 COMMENT '商家ID',
    `total_amount`  DECIMAL(10, 2)  NOT NULL                 COMMENT '订单总金额',
    `pay_amount`    DECIMAL(10, 2)  NOT NULL                 COMMENT '实付金额',
    `points_used`   INT             NOT NULL DEFAULT 0       COMMENT '实际使用积分',
    `pay_status`    TINYINT         NOT NULL DEFAULT 0       COMMENT '支付状态(0-未支付,1-已支付,2-已退款)',
    `order_status`  TINYINT         NOT NULL DEFAULT 1       COMMENT '订单状态(0-已取消,1-待付款,2-待发货,3-待收货,4-已完成)',
    `refund_status` TINYINT         NOT NULL DEFAULT 0       COMMENT '退款状态(0-无退款,1-待审核,2-退款成功,3-退款拒绝,4-处理中)',
    `shipping_type` TINYINT         NOT NULL DEFAULT 1       COMMENT '发货方式(1-快递,2-到店自提)',
    `shipping_company` VARCHAR(50)  DEFAULT NULL             COMMENT '物流公司',
    `tracking_no`   VARCHAR(100)    DEFAULT NULL             COMMENT '物流单号',
    `pickup_code`   VARCHAR(50)     DEFAULT NULL             COMMENT '自提码',
    `receiver_name` VARCHAR(50)     DEFAULT NULL             COMMENT '收货人姓名',
    `receiver_phone` VARCHAR(20)    DEFAULT NULL             COMMENT '收货人电话',
    `receiver_address` VARCHAR(500) DEFAULT NULL             COMMENT '收货地址',
    `remark`        VARCHAR(500)    DEFAULT NULL             COMMENT '备注',
    `pay_time`      DATETIME        DEFAULT NULL             COMMENT '支付时间',
    `ship_time`     DATETIME        DEFAULT NULL             COMMENT '发货时间',
    `receive_time`  DATETIME        DEFAULT NULL             COMMENT '收货时间',
    `transaction_id` VARCHAR(64)    DEFAULT NULL             COMMENT '支付渠道交易号',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除(0-未删除,1-已删除)',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_merchant_id` (`merchant_id`),
    KEY `idx_order_status` (`order_status`),
    KEY `idx_create_time` (`create_time`),
    CONSTRAINT `fk_order_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_order_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- ============================================================
-- 15. 订单明细表
-- ============================================================
DROP TABLE IF EXISTS `order_item`;
CREATE TABLE `order_item` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `order_id`      BIGINT          NOT NULL                 COMMENT '订单ID',
    `product_id`    BIGINT          NOT NULL                 COMMENT '商品ID',
    `spec_id`       BIGINT          DEFAULT NULL             COMMENT '规格ID',
    `spec_name`     VARCHAR(100)    DEFAULT NULL             COMMENT '规格名称(下单时快照)',
    `product_name`  VARCHAR(200)    NOT NULL                 COMMENT '商品名称(下单时快照)',
    `product_image` VARCHAR(500)    DEFAULT NULL             COMMENT '商品图片(下单时快照)',
    `price`         DECIMAL(10, 2)  NOT NULL                 COMMENT '单价(下单时快照)',
    `quantity`      INT             NOT NULL                 COMMENT '数量',
    `subtotal`      DECIMAL(10, 2)  NOT NULL                 COMMENT '小计金额',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除(0-未删除,1-已删除)',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_product_id` (`product_id`),
    CONSTRAINT `fk_order_item_order` FOREIGN KEY (`order_id`) REFERENCES `order` (`id`),
    CONSTRAINT `fk_order_item_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单明细表';

-- ============================================================
-- 16. 兑换商品表
-- ============================================================
DROP TABLE IF EXISTS `exchange_product`;
CREATE TABLE `exchange_product` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `merchant_id`   BIGINT          NOT NULL                 COMMENT '商家ID',
    `name`          VARCHAR(200)    NOT NULL                 COMMENT '兑换商品名称',
    `image`         VARCHAR(500)    DEFAULT NULL             COMMENT '商品图片URL',
    `description`   TEXT            DEFAULT NULL             COMMENT '商品描述',
    `points_required` INT           NOT NULL                 COMMENT '所需积分',
    `stock`         INT             NOT NULL DEFAULT 0       COMMENT '库存',
    `status`        TINYINT         NOT NULL DEFAULT 1       COMMENT '状态(0-下架,1-上架)',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除(0-未删除,1-已删除)',
    PRIMARY KEY (`id`),
    KEY `idx_merchant_id` (`merchant_id`),
    CONSTRAINT `fk_exchange_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='兑换商品表';

-- ============================================================
-- 17. 兑换记录表
-- ============================================================
DROP TABLE IF EXISTS `exchange_record`;
CREATE TABLE `exchange_record` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `exchange_no`   VARCHAR(40)     NOT NULL                 COMMENT '兑换单号',
    `request_no`    VARCHAR(64)     NOT NULL                 COMMENT '客户端请求号',
    `user_id`       BIGINT          NOT NULL                 COMMENT '用户ID',
    `exchange_product_id` BIGINT   NOT NULL                 COMMENT '兑换商品ID',
    `product_name`  VARCHAR(200)    NOT NULL                 COMMENT '商品名称(兑换时快照)',
    `product_image` VARCHAR(500)    DEFAULT NULL             COMMENT '商品图片(兑换时快照)',
    `points_cost`   INT             NOT NULL                 COMMENT '消耗积分',
    `quantity`      INT             NOT NULL DEFAULT 1       COMMENT '兑换数量',
    `status`        TINYINT         NOT NULL DEFAULT 1       COMMENT '状态(0-已取消,1-待发货,2-已发货,3-已完成)',
    `receiver_name` VARCHAR(50)     DEFAULT NULL             COMMENT '收货人姓名',
    `receiver_phone` VARCHAR(20)    DEFAULT NULL             COMMENT '收货人电话',
    `receiver_address` VARCHAR(500) DEFAULT NULL             COMMENT '收货地址',
    `remark`        VARCHAR(500)    DEFAULT NULL             COMMENT '备注',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除(0-未删除,1-已删除)',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_exchange_no` (`exchange_no`),
    UNIQUE KEY `uk_user_request_no` (`user_id`, `request_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_exchange_product_id` (`exchange_product_id`),
    CONSTRAINT `fk_exchange_record_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_exchange_record_product` FOREIGN KEY (`exchange_product_id`) REFERENCES `exchange_product` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='兑换记录表';


-- ============================================================
-- 初始数据
-- ============================================================

-- 商家初始数据 (密码为 admin123 的BCrypt加密)
INSERT INTO `merchant` (`id`, `name`, `address`, `latitude`, `longitude`, `phone`, `username`, `password`) VALUES
(1, 'TCG卡牌旗舰店', '上海市浦东新区张江高科技园区博云路2号', 31.2047370, 121.5897740, '021-12345678', 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi');

-- 用户初始数据
INSERT INTO `user` (`id`, `openid`, `nickname`, `avatar_url`, `phone`, `total_points`, `available_points`) VALUES
(1, 'wx_openid_user1', '小明', 'https://example.com/avatar1.png', '13800138001', 500, 500),
(2, 'wx_openid_user2', '小红', 'https://example.com/avatar2.png', '13800138002', 320, 320),
(3, 'wx_openid_user3', '小刚', 'https://example.com/avatar3.png', '13800138003', 180, 180);

-- 用户地址初始数据
INSERT INTO `user_address` (`user_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `is_default`) VALUES
(1, '小明', '13800138001', '上海市', '上海市', '浦东新区', '张江高科技园区博云路2号1号楼', 1),
(2, '小红', '13800138002', '上海市', '上海市', '徐汇区', '漕宝路120弄6号', 1);

-- 活动初始数据 (包含1个免费活动)
INSERT INTO `activity` (`id`, `merchant_id`, `title`, `description`, `format`, `start_time`, `end_time`, `address`, `latitude`, `longitude`, `max_participants`, `current_participants`, `fee_cents`, `count_for_lottery`, `prize_info`, `status`, `cover_image`) VALUES
(1, 1, '周末TCG卡牌公开赛', '面向所有卡牌爱好者的公开赛事，采用瑞士制赛制', 1, DATE_ADD(NOW(), INTERVAL 7 DAY), DATE_ADD(NOW(), INTERVAL 7 DAY, INTERVAL 5 HOUR), '上海市浦东新区张江高科技园区博云路2号', 31.2047370, 121.5897740, 64, 25, 5000, 1, '冠军:卡牌套装×1 + 积分200\n亚军:卡包×3 + 积分100\n季军:卡包×1 + 积分50', 1, 'https://example.com/activity1.jpg'),
(2, 1, 'TCG新手友谊赛', '免费参加的新手友好赛事，适合初学者', 1, DATE_ADD(NOW(), INTERVAL 14 DAY), DATE_ADD(NOW(), INTERVAL 14 DAY, INTERVAL 4 HOUR), '上海市浦东新区张江高科技园区博云路2号', 31.2047370, 121.5897740, 32, 12, 0, 1, '参与奖:积分20', 1, 'https://example.com/activity2.jpg'),
(3, 1, 'TCG精英淘汰赛', '高水平淘汰赛，仅限资深玩家参加', 2, DATE_ADD(NOW(), INTERVAL 21 DAY), DATE_ADD(NOW(), INTERVAL 21 DAY, INTERVAL 6 HOUR), '上海市浦东新区张江高科技园区博云路2号', 31.2047370, 121.5897740, 16, 8, 10000, 1, '冠军:限定卡牌×1 + 积分500\n亚军:卡盒×1 + 积分300', 1, 'https://example.com/activity3.jpg');

-- 报名初始数据
INSERT INTO `enrollment` (`activity_id`, `user_id`, `payment_amount_cents`, `payment_status`, `enrollment_status`, `order_no`, `transaction_id`) VALUES
(1, 1, 5000, 1, 1, 'ENR20240101001', '420000000020240101001'),
(1, 2, 5000, 1, 1, 'ENR20240101002', '420000000020240101002'),
(2, 1, 0, 1, 1, 'ENR20240101003', NULL);

-- 签到初始数据
INSERT INTO `check_in` (`enrollment_id`, `user_id`, `activity_id`, `checkin_type`, `latitude`, `longitude`, `distance`, `status`) VALUES
(1, 1, 1, 1, 31.2048000, 121.5898000, 15.50, 1),
(2, 2, 1, 2, 31.2047370, 121.5897740, 0.00, 1);

-- 战绩初始数据
INSERT INTO `match_record` (`activity_id`, `user_id`, `rank`, `win_count`, `lose_count`, `points_earned`) VALUES
(1, 1, 3, 4, 1, 50),
(1, 2, 5, 3, 2, 20);

-- 积分记录初始数据
INSERT INTO `points_record` (`user_id`, `points`, `source_type`, `source_id`, `description`, `balance_after`) VALUES
(1, 10, 1, 1, '报名活动:周末TCG卡牌公开赛', 10),
(1, 5, 2, 1, '签到成功:周末TCG卡牌公开赛', 15),
(1, 20, 3, 1, '参赛奖励:周末TCG卡牌公开赛', 35),
(1, 50, 4, 1, '获得季军:周末TCG卡牌公开赛', 85),
(2, 10, 1, 2, '报名活动:周末TCG卡牌公开赛', 10),
(2, 5, 2, 2, '签到成功:周末TCG卡牌公开赛', 15),
(2, 20, 3, 2, '参赛奖励:周末TCG卡牌公开赛', 35),
(3, 10, 1, 3, '报名活动:TCG新手友谊赛', 10);

-- 积分规则初始数据
INSERT INTO `points_rule` (`merchant_id`, `rule_name`, `source_type`, `points`, `daily_limit`) VALUES
(1, '报名积分', 1, 10, 50),
(1, '签到积分', 2, 5, 30),
(1, '参赛积分', 3, 20, 100),
(1, '获胜积分', 4, 50, 200);

-- 商品分类初始数据
INSERT INTO `product_category` (`merchant_id`, `name`, `sort_order`) VALUES
(1, '卡牌', 1),
(1, '卡包', 2),
(1, '卡盒', 3),
(1, '周边配件', 4);

-- 商品初始数据
INSERT INTO `product` (`id`, `merchant_id`, `category_id`, `name`, `cover_image`, `images`, `description`, `base_price`, `total_stock`, `status`, `is_multi_spec`) VALUES
(1, 1, 1, 'TCG闪卡-烈焰龙', 'https://example.com/product1_cover.jpg', '[\"https://example.com/product1_1.jpg\",\"https://example.com/product1_2.jpg\",\"https://example.com/product1_3.jpg\"]', '稀有度SR的烈焰龙闪卡，收藏必备', 199.00, 50, 1, 1),
(2, 1, 2, 'TCG基础卡包(5张)', 'https://example.com/product2_cover.jpg', '[\"https://example.com/product2_1.jpg\",\"https://example.com/product2_2.jpg\"]', '包含5张随机卡牌的基础卡包', 50.00, 200, 1, 0),
(3, 1, 3, 'TCG高端卡盒(50张)', 'https://example.com/product3_cover.jpg', '[\"https://example.com/product3_1.jpg\",\"https://example.com/product3_2.jpg\",\"https://example.com/product3_3.jpg\"]', '包含50张卡牌的高端卡盒，有几率获得稀有卡', 488.00, 30, 1, 1),
(4, 1, 4, 'TCG卡套(50张)', 'https://example.com/product4_cover.jpg', '[\"https://example.com/product4_1.jpg\",\"https://example.com/product4_2.jpg\"]', '高品质卡套，保护你的卡牌', 35.00, 500, 1, 1),
(5, 1, 4, 'TCG卡垫', 'https://example.com/product5_cover.jpg', '[\"https://example.com/product5_1.jpg\",\"https://example.com/product5_2.jpg\"]', '精美图案卡垫，提升对战体验', 88.00, 100, 1, 0);

-- 商品规格初始数据
INSERT INTO `product_spec` (`product_id`, `spec_name`, `price`, `stock`, `sku_code`) VALUES
(1, '版本A-标准版', 199.00, 30, 'CARD-FLAME-A'),
(1, '版本B-限定版', 399.00, 20, 'CARD-FLAME-B'),
(3, '标准版', 488.00, 20, 'BOX-STD'),
(3, '豪华版', 688.00, 10, 'BOX-DLX'),
(4, '透明色', 35.00, 200, 'SLEEVE-CLEAR'),
(4, '黑色', 35.00, 200, 'SLEEVE-BLACK'),
(4, '彩色混装', 45.00, 100, 'SLEEVE-COLOR');

-- 兑换商品初始数据
INSERT INTO `exchange_product` (`merchant_id`, `name`, `image`, `description`, `points_required`, `stock`, `status`) VALUES
(1, 'TCG限定卡套(10张)', 'https://example.com/exchange1.jpg', '仅限积分兑换的限定卡套', 200, 50, 1),
(1, 'TCG纪念钥匙扣', 'https://example.com/exchange2.jpg', '限量版TCG主题钥匙扣', 150, 100, 1),
(1, 'TCG卡包1包', 'https://example.com/exchange3.jpg', '包含5张卡牌的基础卡包', 300, 30, 1);

-- ============================================================
-- 18. 奖品表
-- ============================================================
DROP TABLE IF EXISTS `lottery_prize`;
CREATE TABLE `lottery_prize` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `merchant_id`   BIGINT          NOT NULL                 COMMENT '商家ID',
    `name`          VARCHAR(200)    NOT NULL                 COMMENT '奖品名称',
    `image`         VARCHAR(500)    DEFAULT NULL             COMMENT '奖品图片URL',
    `description`   TEXT            DEFAULT NULL             COMMENT '奖品描述',
    `stock`         INT             NOT NULL DEFAULT 0       COMMENT '库存数量',
    `win_rate`      DECIMAL(5, 4)   NOT NULL DEFAULT 0.0000  COMMENT '中奖概率(0.0000-1.0000)',
    `level`         TINYINT         NOT NULL DEFAULT 3       COMMENT '奖品等级(1-特等奖,2-一等奖,3-二等奖,4-三等奖,5-参与奖)',
    `sort_order`    INT             NOT NULL DEFAULT 0       COMMENT '排序号(用于九宫格布局)',
    `status`        TINYINT         NOT NULL DEFAULT 1       COMMENT '状态(0-禁用,1-启用)',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除(0-未删除,1-已删除)',
    PRIMARY KEY (`id`),
    KEY `idx_merchant_id` (`merchant_id`),
    CONSTRAINT `fk_prize_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='奖品表';

-- ============================================================
-- 19. 活动奖品关联表
-- ============================================================
DROP TABLE IF EXISTS `activity_prize`;
CREATE TABLE `activity_prize` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `activity_id`   BIGINT          NOT NULL                 COMMENT '活动ID',
    `prize_id`      BIGINT          NOT NULL                 COMMENT '奖品ID',
    `stock`         INT             NOT NULL DEFAULT 0       COMMENT '本活动可用奖品库存',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted`       TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除(0-未删除,1-已删除)',
    PRIMARY KEY (`id`),
    KEY `idx_activity_id` (`activity_id`),
    KEY `idx_prize_id` (`prize_id`),
    UNIQUE KEY `uk_activity_prize` (`activity_id`, `prize_id`),
    CONSTRAINT `fk_ap_activity` FOREIGN KEY (`activity_id`) REFERENCES `activity` (`id`),
    CONSTRAINT `fk_ap_prize` FOREIGN KEY (`prize_id`) REFERENCES `lottery_prize` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='活动奖品关联表';

-- ============================================================
-- 20. 抽奖记录表 (支持报名+统一开奖模式)
-- ============================================================
DROP TABLE IF EXISTS `lottery_record`;
CREATE TABLE `lottery_record` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    `activity_id`   BIGINT          NOT NULL                 COMMENT '活动ID',
    `user_id`       BIGINT          NOT NULL                 COMMENT '用户ID',
    `prize_id`      BIGINT          DEFAULT NULL             COMMENT '中奖奖品ID(报名时为NULL,开奖后填入)',
    `prize_name`    VARCHAR(200)    DEFAULT NULL             COMMENT '奖品名称(中奖时快照)',
    `prize_image`   VARCHAR(500)    DEFAULT NULL             COMMENT '奖品图片(中奖时快照)',
    `type`          TINYINT         NOT NULL DEFAULT 1       COMMENT '记录类型(1-报名记录,2-中奖记录)',
    `status`        TINYINT         NOT NULL DEFAULT 0       COMMENT '状态(0-待开奖,1-中奖待领取,2-已领取,3-未中奖)',
    `enroll_time`   DATETIME        NOT NULL                 COMMENT '报名时间',
    `win_time`      DATETIME        DEFAULT NULL             COMMENT '中奖时间(开奖时写入)',
    `claim_time`    DATETIME        DEFAULT NULL             COMMENT '领取时间',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT         NOT NULL DEFAULT 0       COMMENT '逻辑删除(0-未删除,1-已删除)',
    PRIMARY KEY (`id`),
    KEY `idx_activity_id` (`activity_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_prize_id` (`prize_id`),
    KEY `idx_type_status` (`type`, `status`),
    UNIQUE KEY `uk_activity_user` (`activity_id`, `user_id`, `type`),
    CONSTRAINT `fk_lr_activity` FOREIGN KEY (`activity_id`) REFERENCES `activity` (`id`),
    CONSTRAINT `fk_lr_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='抽奖记录表';

-- 奖品初始数据
INSERT INTO `lottery_prize` (`id`, `merchant_id`, `name`, `image`, `description`, `stock`, `win_rate`, `level`, `sort_order`) VALUES
(1, 1, '限量闪卡-烈焰龙', 'https://example.com/prize1.jpg', 'TCG限定版稀有闪卡', 1, 0.0100, 1, 4),
(2, 1, '高端卡盒', 'https://example.com/prize2.jpg', '包含50张卡牌的高端卡盒', 2, 0.0500, 2, 2),
(3, 1, '基础卡包', 'https://example.com/prize3.jpg', '包含5张随机卡牌', 5, 0.1500, 3, 6),
(4, 1, '纪念钥匙扣', 'https://example.com/prize4.jpg', 'TCG主题钥匙扣', 10, 0.3000, 4, 0),
(5, 1, '积分50点', NULL, '直接获得50积分', 100, 0.0000, 5, 8),
(6, 1, '谢谢参与', NULL, '下次再来哦', 9999, 0.4900, 5, NULL);

-- 活动奖品关联初始数据 (活动1关联奖品)
INSERT INTO `activity_prize` (`activity_id`, `prize_id`, `stock`) VALUES
(1, 1, 1), (1, 2, 2), (1, 3, 5), (1, 4, 10), (1, 5, 100), (1, 6, 9999);

SET FOREIGN_KEY_CHECKS = 1;
