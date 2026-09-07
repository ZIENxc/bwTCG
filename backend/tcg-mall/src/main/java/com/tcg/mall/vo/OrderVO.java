package com.tcg.mall.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** 管理端与小程序共用的订单展示对象。 */
@Data
public class OrderVO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String orderNo;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;
    private String nickname;
    private List<OrderItemVO> items;
    private Integer totalCount;
    private BigDecimal goodsAmount;
    private BigDecimal freightAmount;
    private BigDecimal totalAmount;
    private BigDecimal actualAmount;
    private Integer pointsUsed;
    private Integer status;
    private Integer payStatus;
    private Integer refundStatus;
    private Integer shippingType;
    private String receiver;
    private String phone;
    private String addressText;
    private Map<String, String> address;
    private String shippingCompany;
    private String trackingNo;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime createdAt;
    private LocalDateTime payTime;
    private LocalDateTime paidAt;
    private LocalDateTime shipTime;
    private LocalDateTime shippedAt;
}
