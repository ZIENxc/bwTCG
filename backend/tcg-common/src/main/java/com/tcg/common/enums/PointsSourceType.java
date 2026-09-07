package com.tcg.common.enums;

import lombok.Getter;

/**
 * 积分来源类型枚举
 * 定义积分获取/消耗的来源
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Getter
public enum PointsSourceType {

    /**
     * 报名活动
     */
    ENROLLMENT(1, "报名活动"),

    /**
     * 签到
     */
    CHECK_IN(2, "签到成功"),

    /**
     * 参赛
     */
    PARTICIPATION(3, "参赛奖励"),

    /**
     * 获胜
     */
    WIN(4, "获胜奖励"),

    /**
     * 积分兑换
     */
    EXCHANGE(5, "积分兑换"),

    /**
     * 管理员调整
     */
    ADMIN_ADJUST(6, "管理员调整"),

    /**
     * 签到撤销冲正
     */
    CHECK_IN_REVERSAL(7, "签到撤销冲正"),

    /** 商品订单积分抵扣。 */
    ORDER_DEDUCTION(8, "商品订单积分抵扣"),

    /** 商品订单取消后退回积分。 */
    ORDER_REFUND(9, "商品订单积分退回");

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
    PointsSourceType(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据类型码获取枚举
     *
     * @param code 类型码
     * @return 积分来源类型枚举
     */
    public static PointsSourceType fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (PointsSourceType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
