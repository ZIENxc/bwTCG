package com.tcg.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 签到记录实体类
 * 对应数据库表：check_in
 * 记录用户签到信息，包含位置校验
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("check_in")
public class CheckIn extends BaseEntity {

    /**
     * 报名ID
     */
    @TableField("enrollment_id")
    private Long enrollmentId;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 活动ID
     */
    @TableField("activity_id")
    private Long activityId;

    /**
     * 签到方式（1-扫码，2-手动）
     */
    @TableField("checkin_type")
    private Integer checkinType;

    /**
     * 签到时用户纬度
     */
    @TableField("latitude")
    private Double latitude;

    /**
     * 签到时用户经度
     */
    @TableField("longitude")
    private Double longitude;

    /**
     * 距店铺距离（米）
     */
    @TableField("distance")
    private Double distance;

    /**
     * 状态（0-签到失败，1-签到成功）
     */
    @TableField("status")
    private Integer status;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}