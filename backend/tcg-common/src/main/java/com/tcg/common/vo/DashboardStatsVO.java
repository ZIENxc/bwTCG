package com.tcg.common.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商家仪表盘统计数据VO
 * 返回当前商家的各项业务指标统计结果
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
public class DashboardStatsVO implements Serializable {

    /**
     * 今日报名数（当前商家活动）
     */
    private Long todayEnrollments;

    /**
     * 待发货订单数
     */
    private Long pendingShipOrders;

    /**
     * 近7天新增活动数
     */
    private Long weekActivities;

    /**
     * 今日销售额（已支付订单实付金额合计）
     */
    private BigDecimal todaySales;

    /**
     * 商品总数
     */
    private Long totalProducts;

    /**
     * 会员总数（平台全部用户）
     */
    private Long totalMembers;

    /**
     * 退款中订单数（退款申请中）
     */
    private Long refundingOrders;

    /**
     * 近7天签到数（当前商家活动）
     */
    private Long weekCheckins;
}
