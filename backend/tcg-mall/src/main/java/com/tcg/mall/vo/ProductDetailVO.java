package com.tcg.mall.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/** 小程序商品详情，包含可选择的 SKU。 */
@Data
public class ProductDetailVO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String name;
    private String coverImage;
    private String coverUrl;
    private List<String> images;
    private String description;
    private BigDecimal basePrice;
    private Integer totalStock;
    private Integer purchaseLimit;
    private Integer supportExpress;
    private Integer supportPickup;
    private Integer pointsPaymentMode;
    private Integer maxPointsPerItem;
    private List<SpecGroup> specs;
    private List<Sku> skuList;

    @Data
    public static class SpecGroup {
        private String id;
        private String name;
        private List<SpecOption> options;
    }

    @Data
    public static class SpecOption {
        @JsonSerialize(using = ToStringSerializer.class)
        private Long id;
        private String name;
        private String value;
    }

    @Data
    public static class Sku {
        @JsonSerialize(using = ToStringSerializer.class)
        private Long id;
        private List<String> specOptionIds;
        private BigDecimal price;
        private Integer stock;
    }
}
