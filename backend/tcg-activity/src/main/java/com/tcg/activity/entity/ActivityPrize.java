package com.tcg.activity.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.tcg.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 活动奖品关联实体类
 * 关联活动与其配置的奖品列表
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("activity_prize")
public class ActivityPrize extends BaseEntity {

    /**
     * 活动ID
     */
    private Long activityId;

    /**
     * 奖品ID
     */
    private Long prizeId;

    /**
     * 本活动可用库存。奖品表中的库存仅作为配置新活动时的默认值。
     */
    @TableField("stock")
    private Integer stock;
}
