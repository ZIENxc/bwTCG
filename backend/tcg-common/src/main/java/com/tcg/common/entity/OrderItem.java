package com.tcg.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 订单明细实体类
 * 对应数据库表：order_item
 * 记录订单中每个商品的快照信息
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_item")
public class OrderItem extends BaseEntity {

    /**
     * 订单ID
     */
    @TableField("order_id")
    private Long orderId;

    /**
     * 商品ID
     */
    @TableField("product_id")
    private Long productId;

    /**
     * 规格ID
     */
    @TableField("spec_id")
    private Long specId;

    /**
     * 规格名称（下单时快照）
     */
    @TableField("spec_name")
    private String specName;

    /**
     * 商品名称（下单时快照）
     */
    @TableField("product_name")
    private String productName;

    /**
     * 商品图片（下单时快照）
     */
    @TableField("product_image")
    private String productImage;

    /**
     * 单价（下单时快照）
     */
    @TableField("price")
    private BigDecimal price;

    /**
     * 数量
     */
    @TableField("quantity")
    private Integer quantity;

    /**
     * 小计金额
     */
    @TableField("subtotal")
    private BigDecimal subtotal;
}