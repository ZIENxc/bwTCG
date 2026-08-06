package com.tcg.activity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 中奖信息VO
 *
 * @author TCG Team
 * @version 2.0.0
 */
@Data
public class WinnerVO {

    /**
     * 抽奖记录ID
     */
    private Long recordId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户昵称
     */
    private String username;

    /**
     * 用户头像
     */
    private String avatar;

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
     * 奖品等级
     */
    private Integer prizeLevel;

    /**
     * 奖品等级描述
     */
    private String prizeLevelDesc;

    /**
     * 中奖时间
     */
    private LocalDateTime winTime;

    /**
     * 领取状态(1-待领取,2-已领取)
     */
    private Integer claimStatus;

    /**
     * 领取状态描述
     */
    private String claimStatusDesc;

    /**
     * 领取时间
     */
    private LocalDateTime claimTime;
}
