package com.tcg.activity.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 奖品VO
 * 用于前端展示奖品信息
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
public class PrizeVO {

    /**
     * 奖品ID
     */
    private Long id;

    /**
     * 奖品名称
     */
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
    private Integer stock;

    /**
     * 中奖概率
     */
    private BigDecimal winRate;

    /**
     * 奖品等级(1-特等奖,2-一等奖,3-二等奖,4-三等奖,5-参与奖)
     */
    private Integer level;

    /**
     * 奖品等级描述
     */
    private String levelDesc;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 状态(0-禁用,1-启用)
     */
    private Integer status;

    /**
     * 是否有库存
     */
    private Boolean hasStock;
}
