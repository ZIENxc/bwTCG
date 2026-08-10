package com.tcg.mall.dto;

import lombok.Data;

/** 购物车新增或数量更新参数。 */
@Data
public class CartItemDTO {
    private Long id;
    private Long productId;
    private Long specId;
    private Integer quantity;
}
