package com.tcg.activity.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tcg.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 奖品实体类
 * 存储活动中可抽取的奖品信息
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("lottery_prize")
public class LotteryPrize extends BaseEntity {

    /**
     * 商家ID
     */
    private Long merchantId;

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
     * 中奖概率(0.0000-1.0000)
     */
    private BigDecimal winRate;

    /**
     * 奖品等级(1-特等奖,2-一等奖,3-二等奖,4-三等奖,5-参与奖)
     */
    private Integer level;

    /**
     * 排序号(用于九宫格布局,0表示跳过该位置)
     */
    private Integer sortOrder;

    /**
     * 状态(0-禁用,1-启用)
     */
    private Integer status;
}
