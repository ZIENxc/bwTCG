package com.tcg.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 兑换商品实体类
 * 对应数据库表：exchange_product
 * 积分兑换商品
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exchange_product")
public class ExchangeProduct extends BaseEntity {

    /**
     * 商家ID
     */
    @TableField("merchant_id")
    private Long merchantId;

    /**
     * 兑换商品名称
     */
    @TableField("name")
    private String name;

    /**
     * 商品图片URL
     */
    @TableField("image")
    private String image;

    /**
     * 商品描述
     */
    @TableField("description")
    private String description;

    /**
     * 所需积分
     */
    @TableField("points_required")
    private Integer pointsRequired;

    /**
     * 库存
     */
    @TableField("stock")
    private Integer stock;

    /**
     * 状态（0-下架，1-上架）
     */
    @TableField("status")
    private Integer status;
}