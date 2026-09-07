package com.tcg.mall.vo;

import lombok.Data;

import java.math.BigDecimal;

/** 小程序购物车展示数据。 */
@Data
public class CartItemVO {
    private Long id;
    private Long productId;
    private Long specId;
    private Integer quantity;
    private String name;
    private String coverUrl;
    private BigDecimal price;
    private String specText;
    private Integer stock;
    private Integer purchaseLimit;
    private Integer supportExpress;
    private Integer supportPickup;
    private Integer pointsPaymentMode;
    private Integer maxPointsPerItem;
}
