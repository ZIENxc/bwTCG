package com.tcg.common.enums;

import lombok.Getter;

/**
 * 支付状态枚举
 * 定义支付状态
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Getter
public enum PayStatus {

    /**
     * 未支付
     */
    UNPAID(0, "未支付"),

    /**
     * 已支付
     */
    PAID(1, "已支付"),

    /**
     * 已退款
     */
    REFUNDED(2, "已退款");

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
    PayStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据状态码获取枚举
     *
     * @param code 状态码
     * @return 支付状态枚举
     */
    public static PayStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (PayStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
