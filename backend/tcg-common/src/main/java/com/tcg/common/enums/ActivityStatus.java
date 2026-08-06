package com.tcg.common.enums;

import lombok.Getter;

/**
 * 活动状态枚举
 * 定义活动的生命周期状态
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Getter
public enum ActivityStatus {

    /**
     * 已取消
     */
    CANCELED(0, "已取消"),

    /**
     * 报名中
     */
    REGISTERING(1, "报名中"),

    /**
     * 进行中
     */
    ONGOING(2, "进行中"),

    /**
     * 已结束
     */
    FINISHED(3, "已结束");

    /**
     * 状态码
     */
    private final Integer code;

    /**
     * 状态描述
     */
    private final String description;

    /**
     * 构造方法
     *
     * @param code        状态码
     * @param description 状态描述
     */
    ActivityStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据状态码获取枚举
     *
     * @param code 状态码
     * @return 活动状态枚举
     */
    public static ActivityStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ActivityStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}