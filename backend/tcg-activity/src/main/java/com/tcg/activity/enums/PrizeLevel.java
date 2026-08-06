package com.tcg.activity.enums;

import lombok.Getter;

/**
 * 奖品等级枚举
 * 定义奖品的等级分类
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Getter
public enum PrizeLevel {

    /**
     * 特等奖
     */
    SPECIAL(1, "特等奖"),

    /**
     * 一等奖
     */
    FIRST(2, "一等奖"),

    /**
     * 二等奖
     */
    SECOND(3, "二等奖"),

    /**
     * 三等奖
     */
    THIRD(4, "三等奖"),

    /**
     * 参与奖
     */
    PARTICIPATION(5, "参与奖");

    private final Integer code;
    private final String description;

    PrizeLevel(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据code获取枚举
     *
     * @param code 等级代码
     * @return 奖品等级枚举
     */
    public static PrizeLevel getByCode(Integer code) {
        for (PrizeLevel level : values()) {
            if (level.getCode().equals(code)) {
                return level;
            }
        }
        return null;
    }
}
