package com.tcg.mall.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;

/** 积分兑换记录展示对象。 */
@Data
public class ExchangeRecordVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String exchangeNo;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;

    private String nickname;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long productId;

    private String productName;

    private String productImage;

    private Integer pointsCost;

    private Integer quantity;

    private Integer status;

    private String receiver;

    private String phone;

    private String addressText;

    private String remark;

    private LocalDateTime createdAt;
}
