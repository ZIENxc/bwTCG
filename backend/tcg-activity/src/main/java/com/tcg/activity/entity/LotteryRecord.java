package com.tcg.activity.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tcg.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 抽奖记录实体类
 * 支持两种记录类型：
 * - type=1: 报名记录（用户报名抽奖但未开奖）
 * - type=2: 中奖记录（开奖后产生的中奖结果）
 *
 * @author TCG Team
 * @version 2.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("lottery_record")
public class LotteryRecord extends BaseEntity {

    /**
     * 活动ID
     */
    private Long activityId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 中奖奖品ID(报名时为NULL,开奖后填入)
     */
    private Long prizeId;

    /**
     * 奖品名称(中奖时快照)
     */
    private String prizeName;

    /**
     * 奖品图片(中奖时快照)
     */
    private String prizeImage;

    /**
     * 记录类型(1-报名记录,2-中奖记录)
     */
    private Integer type;

    /**
     * 状态(0-待开奖,1-中奖待领取,2-已领取,3-未中奖)
     */
    private Integer status;

    /**
     * 报名时间
     */
    private LocalDateTime enrollTime;

    /**
     * 中奖时间(开奖时写入)
     */
    private LocalDateTime winTime;

    /**
     * 领取时间
     */
    private LocalDateTime claimTime;
}
