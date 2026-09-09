package com.tcg.activity.service;

import com.tcg.common.entity.Enrollment;

/**
 * 报名服务接口
 * 提供活动报名相关业务逻辑
 *
 * @author TCG Team
 * @version 1.0.0
 */
public interface EnrollmentService {

    /**
     * 创建报名（免费活动直接报名，收费活动创建支付订单）
     *
     * @param activityId 活动ID
     * @param userId     用户ID
     * @return 报名信息（包含支付订单信息）
     */
    Enrollment createEnrollment(Long activityId, Long userId);

    /**
     * 取消报名
     *
     * @param activityId 活动ID
     * @param userId     用户ID
     */
    void cancelEnrollment(Long activityId, Long userId);

    /**
     * 处理微信支付回调
     *
     * @param orderNo       订单号
     * @param transactionId 微信交易号
     */
    void handlePaymentCallback(String orderNo, String transactionId);

    /**
     * 处理带支付金额和附加数据校验的微信支付回调。
     *
     * @param orderNo          商户订单号
     * @param transactionId    微信交易号
     * @param paidAmountCents  微信实际支付金额（分）
     * @param attach           微信订单附加数据
     */
    void handlePaymentCallback(String orderNo, String transactionId,
                               Long paidAmountCents, String attach);

    /** 关闭超时未支付报名并释放活动名额。 */
    int closeExpiredUnpaidEnrollments(java.time.LocalDateTime cutoff);

    /**
     * 活动退款
     *
     * @param activityId 活动ID
     * @param userId     用户ID
     */
    void refund(Long activityId, Long userId);

    /** 处理微信退款成功通知。 */
    void completeRefundByOrderNo(String orderNo, Long refundAmountCents);

    /** 活动由商家取消后，关闭全部报名并为已付款报名原路退款。 */
    void refundAllForCanceledActivity(Long activityId);

    /**
     * 根据用户ID和活动ID查询报名记录
     *
     * @param userId     用户ID
     * @param activityId 活动ID
     * @return 报名记录
     */
    Enrollment getByUserAndActivity(Long userId, Long activityId);
}
