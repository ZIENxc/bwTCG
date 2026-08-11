package com.tcg.mall.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 用户提交积分兑换请求。 */
@Data
public class ExchangeCreateDTO {

    @NotNull(message = "兑换商品不能为空")
    private Long productId;

    @Min(value = 1, message = "兑换数量必须大于0")
    @Max(value = 99, message = "单次最多兑换99件")
    private Integer quantity = 1;

    @NotNull(message = "请选择收货地址")
    private Long addressId;

    @NotBlank(message = "请求号不能为空")
    @Size(max = 64, message = "请求号不能超过64个字符")
    private String requestNo;

    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
