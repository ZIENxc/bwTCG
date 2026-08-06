package com.tcg.activity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 奖品创建/更新请求DTO
 * 用于商家创建或更新奖品
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
public class PrizeDTO {

    /**
     * 奖品ID(更新时必填)
     */
    private Long id;

    /**
     * 奖品名称
     */
    @NotBlank(message = "奖品名称不能为空")
    private String name;

    /**
     * 奖品图片URL
     */
    private String image;

    /**
     * 奖品描述
     */
    private String description;

    /**
     * 库存数量
     */
    @NotNull(message = "库存数量不能为空")
    private Integer stock;

    /**
     * 中奖概率(0.0000-1.0000)
     */
    private BigDecimal winRate;

    /**
     * 奖品等级(1-特等奖,2-一等奖,3-二等奖,4-三等奖,5-参与奖)
     */
    @NotNull(message = "奖品等级不能为空")
    private Integer level;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 状态(0-禁用,1-启用)
     */
    private Integer status;
}
