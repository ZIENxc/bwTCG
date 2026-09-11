package com.tcg.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品实体类
 * 对应数据库表：product
 * 支持多规格商品
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "product", autoResultMap = true)
public class Product extends BaseEntity {

    /**
     * 商家ID
     */
    @TableField("merchant_id")
    private Long merchantId;

    /**
     * 分类ID
     */
    @TableField("category_id")
    private Long categoryId;

    /**
     * 商品名称
     */
    @TableField("name")
    private String name;

    /**
     * 封面图URL
     */
    @TableField("cover_image")
    private String coverImage;

    /**
     * 商品图片（JSON数组，自动与List<String>互转）
     */
    @TableField(value = "images", typeHandler = JacksonTypeHandler.class)
    private List<String> images;

    /**
     * 商品描述
     */
    @TableField("description")
    private String description;

    /**
     * 基础价格
     */
    @TableField("base_price")
    private BigDecimal basePrice;

    /** 支付模式：0-仅现金，1-现金或积分抵扣，2-仅积分。 */
    @TableField("points_payment_mode")
    private Integer pointsPaymentMode;

    /** 每件商品最多可使用的积分；仅积分商品表示每件所需积分。 */
    @TableField("max_points_per_item")
    private Integer maxPointsPerItem;

    /**
     * 总库存（所有规格合计）
     */
    @TableField("total_stock")
    private Integer totalStock;

    /**
     * 状态（0-下架，1-上架）
     */
    @TableField("status")
    private Integer status;

    /**
     * 是否多规格（0-否，1-是）
     */
    @TableField("is_multi_spec")
    private Integer isMultiSpec;

    /**
     * 单个小程序账号限购数量（0表示不限购）
     */
    @TableField("purchase_limit")
    private Integer purchaseLimit;

    /**
     * 是否支持快递邮寄（0-否，1-是）
     */
    @TableField("support_express")
    private Integer supportExpress;

    /**
     * 是否支持到店自提（0-否，1-是）
     */
    @TableField("support_pickup")
    private Integer supportPickup;

    /**
     * 商品规格列表，仅用于管理端创建、编辑和详情回显，不映射 product 表字段。
     */
    @TableField(exist = false)
    private List<ProductSpec> specs;
}
