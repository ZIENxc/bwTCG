package com.tcg.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 商品规格实体类
 * 对应数据库表：product_spec
 * 每个规格独立管理库存和价格
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("product_spec")
public class ProductSpec extends BaseEntity {

    /**
     * 商品ID
     */
    @TableField("product_id")
    private Long productId;

    /**
     * 规格名称（如：版本A、颜色-红色）
     */
    @TableField("spec_name")
    private String specName;

    /**
     * 规格价格
     */
    @TableField("price")
    private BigDecimal price;

    /**
     * 规格库存
     */
    @TableField("stock")
    private Integer stock;

    /**
     * SKU编码
     */
    @TableField("sku_code")
    private String skuCode;
}