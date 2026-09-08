package com.tcg.common.enums;

import lombok.Getter;

/**
 * 退款状态枚举
 * 定义退款处理状态
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Getter
public enum RefundStatus {

    /**
     * 无退款
     */
    NONE(0, "无退款"),

    /**
     * 退款申请中
     */
    PENDING(1, "退款申请中"),

    /**
     * 退款成功
     */
    SUCCESS(2, "退款成功"),

    /**
     * 退款拒绝
     */
    REJECTED(3, "退款拒绝"),

    /**
     * 已提交支付渠道，等待退款结果
     */
    PROCESSING(4, "退款处理中");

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
    RefundStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据状态码获取枚举
     *
     * @param code 状态码
     * @return 退款状态枚举
     */
    public static RefundStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (RefundStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
