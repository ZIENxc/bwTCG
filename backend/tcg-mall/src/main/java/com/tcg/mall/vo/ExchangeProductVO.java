package com.tcg.mall.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;

/** 积分兑换商品展示对象。 */
@Data
public class ExchangeProductVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String name;

    private String coverImage;

    private String description;

    private Integer pointsCost;

    private Integer stock;

    private Integer exchangedCount;

    private Integer status;

    private LocalDateTime createdAt;
}
