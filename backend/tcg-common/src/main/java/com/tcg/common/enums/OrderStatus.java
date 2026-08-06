package com.tcg.common.enums;

import lombok.Getter;

/**
 * 订单状态枚举
 * 定义订单的生命周期状态
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Getter
public enum OrderStatus {

    /**
     * 已取消
     */
    CANCELED(0, "已取消"),

    /**
     * 待付款
     */
    UNPAID(1, "待付款"),

    /**
     * 待发货
     */
    UN_SHIPPED(2, "待发货"),

    /**
     * 待收货
     */
    SHIPPED(3, "待收货"),

    /**
     * 已完成
     */
    COMPLETED(4, "已完成");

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
    OrderStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据状态码获取枚举
     *
     * @param code 状态码
     * @return 订单状态枚举
     */
    public static OrderStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (OrderStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}