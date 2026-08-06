package com.tcg.common.enums;

import lombok.Getter;

/**
 * 用户类型枚举
 * 定义系统支持的用户类型
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Getter
public enum UserType {

    /**
     * 普通用户（C端）
     */
    USER("user", "普通用户"),

    /**
     * 商家用户（B端）
     */
    MERCHANT("merchant", "商家用户");

    /**
     * 类型编码
     */
    private final String code;

    /**
     * 类型描述
     */
    private final String description;

    /**
     * 构造方法
     *
     * @param code        类型编码
     * @param description 类型描述
     */
    UserType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据编码获取枚举
     *
     * @param code 类型编码
     * @return 用户类型枚举
     */
    public static UserType fromCode(String code) {
        for (UserType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}