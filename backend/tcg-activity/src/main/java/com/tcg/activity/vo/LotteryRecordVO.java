package com.tcg.activity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 抽奖记录VO
 * 用于返回用户的抽奖历史记录
 * 支持两种记录类型：报名记录(type=1)和中奖记录(type=2)
 *
 * @author TCG Team
 * @version 2.0.0
 */
@Data
public class LotteryRecordVO {

    /**
     * 记录ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 活动ID
     */
    private Long activityId;

    /**
     * 活动标题
     */
    private String activityTitle;

    /**
     * 记录类型(1-报名记录,2-中奖记录)
     */
    private Integer type;

    /**
     * 奖品ID
     */
    private Long prizeId;

    /**
     * 奖品名称
     */
    private String prizeName;

    /**
     * 奖品图片
     */
    private String prizeImage;

    /**
     * 是否中奖(type=2表示中奖)
     */
    private Boolean isWin;

    /**
     * 状态(0-待开奖,1-中奖待领取,2-已领取,3-未中奖)
     */
    private Integer status;

    /**
     * 状态描述
     */
    private String statusDesc;

    /**
     * 报名时间
     */
    private LocalDateTime enrollTime;

    /**
     * 中奖时间
     */
    private LocalDateTime winTime;

    /**
     * 领取时间
     */
    private LocalDateTime claimTime;
}
