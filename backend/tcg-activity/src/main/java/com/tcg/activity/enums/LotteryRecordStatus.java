package com.tcg.activity.enums;

import lombok.Getter;

/**
 * 抽奖记录状态枚举
 * 定义抽奖记录的生命周期状态
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Getter
public enum LotteryRecordStatus {

    /**
     * 已失效
     */
    PENDING_DRAW(0, "待开奖"),

    /**
     * 待领取
     */
    PENDING_CLAIM(1, "待领取"),

    /**
     * 已领取
     */
    CLAIMED(2, "已领取"),

    /**
     * 已使用
     */
    NOT_WON(3, "未中奖");

    private final Integer code;
    private final String description;

    LotteryRecordStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据code获取枚举
     *
     * @param code 状态代码
     * @return 抽奖记录状态枚举
     */
    public static LotteryRecordStatus getByCode(Integer code) {
        for (LotteryRecordStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
