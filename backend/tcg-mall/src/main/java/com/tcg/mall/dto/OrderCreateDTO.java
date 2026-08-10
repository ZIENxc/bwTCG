package com.tcg.mall.dto;

import lombok.Data;

import java.util.List;

/** 小程序创建订单参数。 */
@Data
public class OrderCreateDTO {
    private List<Item> items;
    private Long addressId;
    private Integer shippingType;
    private String remark;

    @Data
    public static class Item {
        private Long productId;
        private Long specId;
        private Long cartId;
        private Integer quantity;
    }
}
