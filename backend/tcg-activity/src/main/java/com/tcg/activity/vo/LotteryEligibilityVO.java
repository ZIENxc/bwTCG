package com.tcg.activity.vo;

import lombok.Data;

/**
 * 抽奖达标状态VO
 * 返回用户当前比赛场次进度和抽奖资格
 *
 * @author TCG Team
 * @version 2.0.0
 */
@Data
public class LotteryEligibilityVO {

    /**
     * 是否已报名活动
     */
    private Boolean enrolled;

    /**
     * 是否达标（比赛场次满足要求）
     */
    private Boolean eligible;

    /**
     * 抽奖所需最低比赛场次
     */
    private Integer requiredMatchCount;

    /**
     * 当前已完成比赛场次
     */
    private Integer currentMatchCount;

    /**
     * 是否已报名抽奖
     */
    private Boolean registered;

    /**
     * 活动是否已开奖
     */
    private Boolean lotteryDrawn;

    /**
     * 中奖奖品名称（如果已开奖且中奖）
     */
    private String prizeName;

    /**
     * 提示信息
     */
    private String message;
}
