package com.tcg.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 积分记录实体类
 * 对应数据库表：points_record
 * 记录积分变动历史
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("points_record")
public class PointsRecord extends BaseEntity {

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 积分变动值（正为获取，负为消耗）
     */
    @TableField("points")
    private Integer points;

    /**
     * 来源类型（1-报名，2-签到，3-参赛，4-获胜，5-兑换，6-管理员调整，7-签到撤销）
     */
    @TableField("source_type")
    private Integer sourceType;

    /**
     * 来源关联ID
     */
    @TableField("source_id")
    private Long sourceId;

    /**
     * 描述
     */
    @TableField("description")
    private String description;

    /**
     * 变动后余额
     */
    @TableField("balance_after")
    private Integer balanceAfter;

    /** 积分到期时间，永久积分使用 9999-12-31 23:59:59。 */
    @TableField("expire_time")
    private LocalDateTime expireTime;

    /** 是否已过期（0-否，1-是）。 */
    @TableField("expired")
    private Integer expired;
}
