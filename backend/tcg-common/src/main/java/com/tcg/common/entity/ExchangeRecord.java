package com.tcg.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 兑换记录实体类
 * 对应数据库表：exchange_record
 * 积分兑换记录
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exchange_record")
public class ExchangeRecord extends BaseEntity {

    /**
     * 兑换单号
     */
    @TableField("exchange_no")
    private String exchangeNo;

    /**
     * 客户端请求号，用于防止重复兑换
     */
    @TableField("request_no")
    private String requestNo;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 兑换商品ID
     */
    @TableField("exchange_product_id")
    private Long exchangeProductId;

    /**
     * 商品名称（兑换时快照）
     */
    @TableField("product_name")
    private String productName;

    /**
     * 商品图片（兑换时快照）
     */
    @TableField("product_image")
    private String productImage;

    /**
     * 消耗积分
     */
    @TableField("points_cost")
    private Integer pointsCost;

    /**
     * 兑换数量
     */
    @TableField("quantity")
    private Integer quantity;

    /**
     * 状态（0-已取消，1-待发货，2-已发货，3-已完成）
     */
    @TableField("status")
    private Integer status;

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
}
