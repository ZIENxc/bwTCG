package com.tcg.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 报名记录实体类
 * 对应数据库表：enrollment
 * 记录用户活动报名信息
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("enrollment")
public class Enrollment extends BaseEntity {

    /**
     * 活动ID
     */
    @TableField("activity_id")
    private Long activityId;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 支付金额
     */
    @TableField("payment_amount")
    private BigDecimal paymentAmount;

    /**
     * 支付状态（0-未支付，1-已支付）
     */
    @TableField("payment_status")
    private Integer paymentStatus;

    /**
     * 报名状态（0-已取消，1-已报名，2-已签到）
     */
    @TableField("enrollment_status")
    private Integer enrollmentStatus;

    /**
     * 微信支付订单号
     */
    @TableField("order_no")
    private String orderNo;

    /**
     * 微信交易号
     */
    @TableField("transaction_id")
    private String transactionId;
}