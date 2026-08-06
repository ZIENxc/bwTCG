package com.tcg.common.enums;

import lombok.Getter;

/**
 * 发货方式枚举
 * 定义商品配送方式
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Getter
public enum ShippingType {

    /**
     * 快递
     */
    EXPRESS(1, "快递配送"),

    /**
     * 到店自提
     */
    PICKUP(2, "到店自提");

    /**
     * 类型码
     */
    private final Integer code;

    /**
     * 类型描述
     */
    private final String description;

    /**
     * 构造方法
     *
     * @param code        类型码
     * @param description 类型描述
     */
    ShippingType(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据类型码获取枚举
     *
     * @param code 类型码
     * @return 发货方式枚举
     */
    public static ShippingType fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ShippingType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}