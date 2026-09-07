package com.tcg.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体类
 * 对应数据库表：order
 * 支持快递配送和到店自提两种方式
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("`order`")
public class Order extends BaseEntity {

    /**
     * 订单号
     */
    @TableField("order_no")
    private String orderNo;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 商家ID
     */
    @TableField("merchant_id")
    private Long merchantId;

    /**
     * 订单总金额
     */
    @TableField("total_amount")
    private BigDecimal totalAmount;

    /**
     * 实付金额
     */
    @TableField("pay_amount")
    private BigDecimal payAmount;

    /** 本单实际使用积分。 */
    @TableField("points_used")
    private Integer pointsUsed;

    /**
     * 支付状态（0-未支付，1-已支付）
     */
    @TableField("pay_status")
    private Integer payStatus;

    /**
     * 订单状态（0-已取消，1-待付款，2-待发货，3-待收货，4-已完成）
     */
    @TableField("order_status")
    private Integer orderStatus;

    /**
     * 退款状态（0-无退款，1-退款申请中，2-退款成功，3-退款拒绝）
     */
    @TableField("refund_status")
    private Integer refundStatus;

    /**
     * 发货方式（1-快递，2-到店自提）
     */
    @TableField("shipping_type")
    private Integer shippingType;

    /**
     * 物流公司
     */
    @TableField("shipping_company")
    private String shippingCompany;

    /**
     * 物流单号
     */
    @TableField("tracking_no")
    private String trackingNo;

    /**
     * 自提码
     */
    @TableField("pickup_code")
    private String pickupCode;

    /**
     * 收货人姓名
     */
    @TableField("receiver_name")
    private String receiverName;

    /**
     * 收货人电话
     */
    @TableField("receiver_phone")
    private String receiverPhone;

    /**
     * 收货地址
     */
    @TableField("receiver_address")
    private String receiverAddress;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 支付时间
     */
    @TableField("pay_time")
    private LocalDateTime payTime;

    /**
     * 发货时间
     */
    @TableField("ship_time")
    private LocalDateTime shipTime;

    /**
     * 收货时间
     */
    @TableField("receive_time")
    private LocalDateTime receiveTime;

    /**
     * 微信交易号
     */
    @TableField("transaction_id")
    private String transactionId;
}
