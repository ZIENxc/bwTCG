package com.tcg.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 积分规则实体类
 * 对应数据库表：points_rule
 * 定义积分获取规则
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("points_rule")
public class PointsRule extends BaseEntity {

    /**
     * 商家ID
     */
    @TableField("merchant_id")
    private Long merchantId;

    /**
     * 规则名称
     */
    @TableField("rule_name")
    private String ruleName;

    /**
     * 来源类型（1-报名，2-签到，3-参赛，4-获胜）
     */
    @TableField("source_type")
    private Integer sourceType;

    /**
     * 积分值
     */
    @TableField("points")
    private Integer points;

    /**
     * 每日积分上限
     */
    @TableField("daily_limit")
    private Integer dailyLimit;

    /**
     * 状态（0-禁用，1-启用）
     */
    @TableField("status")
    private Integer status;
}