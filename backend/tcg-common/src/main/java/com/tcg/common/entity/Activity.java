package com.tcg.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 活动实体类
 * 对应数据库表：activity
 * 存储活动/赛事信息，支持多种赛制和状态流转
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("activity")
public class Activity extends BaseEntity {

    /**
     * 商家ID
     */
    @TableField("merchant_id")
    private Long merchantId;

    /**
     * 活动类型（1-赛事活动，2-抽奖活动）
     */
    @TableField("type")
    private Integer type;

    /**
     * 活动标题
     */
    @TableField("title")
    private String title;

    /**
     * 活动描述
     */
    @TableField("description")
    private String description;

    /**
     * 赛制（1-瑞士制，2-淘汰赛，3-混合赛制）
     */
    @TableField("format")
    private Integer format;

    /** 报名开始时间。 */
    @TableField("enroll_start_time")
    private LocalDateTime enrollStartTime;

    /** 报名结束时间。 */
    @TableField("enroll_end_time")
    private LocalDateTime enrollEndTime;

    /**
     * 活动开始时间
     */
    @TableField("start_time")
    private LocalDateTime startTime;

    /**
     * 活动结束时间
     */
    @TableField("end_time")
    private LocalDateTime endTime;

    /**
     * 活动地点
     */
    @TableField("address")
    private String address;

    /**
     * 纬度（用于签到校验）
     */
    @TableField("latitude")
    private Double latitude;

    /**
     * 经度（用于签到校验）
     */
    @TableField("longitude")
    private Double longitude;

    /**
     * 最大参与人数（0表示不限）
     */
    @TableField("max_participants")
    private Integer maxParticipants;

    /**
     * 当前报名人数
     */
    @TableField("current_participants")
    private Integer currentParticipants;

    /**
     * 报名费（0表示免费活动）
     */
    @TableField("fee_cents")
    private Long feeCents;

    /** 用户成功签到后获得的积分。 */
    @TableField("check_in_points")
    private Integer checkInPoints;

    /** 是否计入抽选参赛次数（0-否，1-是，默认1）。 */
    @TableField("count_for_lottery")
    private Integer countForLottery;

    /**
     * 奖品信息
     */
    @TableField("prize_info")
    private String prizeInfo;

    /**
     * 抽奖所需最低比赛场次（0表示不限制）
     */
    @TableField("required_match_count")
    private Integer requiredMatchCount;

    /**
     * 是否已开奖（0-未开奖，1-已开奖）
     */
    @TableField("lottery_drawn")
    private Integer lotteryDrawn;

    /**
     * 开奖时间
     */
    @TableField("draw_time")
    private LocalDateTime drawTime;

    /**
     * 状态（0-已取消，1-报名中，2-进行中，3-已结束）
     */
    @TableField("status")
    private Integer status;

    /**
     * 封面图URL
     */
    @TableField("cover_image")
    private String coverImage;
}
