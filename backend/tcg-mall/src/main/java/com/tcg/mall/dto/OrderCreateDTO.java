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
        /** 该订单项希望使用的积分；仅积分商品由服务端自动按商品配置计算。 */
        private Integer pointsToUse;
    }
}
