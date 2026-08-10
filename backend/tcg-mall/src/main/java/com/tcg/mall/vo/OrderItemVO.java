package com.tcg.mall.vo;

import lombok.Data;

import java.math.BigDecimal;

/** 订单商品快照展示对象，兼容管理端和小程序字段。 */
@Data
public class OrderItemVO {
    private Long productId;
    private Long specId;
    private String productName;
    private String name;
    private String coverImage;
    private String coverUrl;
    private String spec;
    private String specText;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal subtotal;
}
