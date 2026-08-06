package com.tcg.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 战绩记录实体类
 * 对应数据库表：match_record
 * 记录用户参赛成绩和积分
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("match_record")
public class MatchRecord extends BaseEntity {

    /**
     * 活动ID
     */
    @TableField("activity_id")
    private Long activityId;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 最终排名
     */
    @TableField("rank")
    private Integer rank;

    /**
     * 胜场数
     */
    @TableField("win_count")
    private Integer winCount;

    /**
     * 败场数
     */
    @TableField("lose_count")
    private Integer loseCount;

    /**
     * 获得积分
     */
    @TableField("points_earned")
    private Integer pointsEarned;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}