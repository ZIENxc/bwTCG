package com.tcg.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tcg.activity.mapper.ActivityMapper;
import com.tcg.activity.mapper.EnrollmentMapper;
import com.tcg.activity.service.EnrollmentService;
import com.tcg.common.constant.CommonConstants;
import com.tcg.common.entity.Activity;
import com.tcg.common.entity.Enrollment;
import com.tcg.common.enums.ActivityStatus;
import com.tcg.common.enums.PayStatus;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.messaging.DomainEvent;
import com.tcg.common.messaging.DomainEventPublisher;
import com.tcg.common.messaging.DomainEventTypes;
import com.tcg.common.result.ResultCode;
import com.tcg.common.service.WechatPayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 报名服务实现类
 * 实现活动报名业务逻辑
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {

    private static final DefaultRedisScript<Long> RELEASE_LOCK_SCRIPT = new DefaultRedisScript<>(
            "if redis.call('get', KEYS[1]) == ARGV[1] then "
                    + "return redis.call('del', KEYS[1]) else return 0 end", Long.class);

    private final ActivityMapper activityMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final DomainEventPublisher eventPublisher;

    @Autowired(required = false)
    private WechatPayService wechatPayService;

    /**
     * 创建报名
     * 1. 检查活动状态和名额
     * 2. 检查是否重复报名
     * 3. 扣减名额（使用Redis锁+乐观锁）
     * 4. 创建报名记录
     *
     * @param activityId 活动ID
     * @param userId     用户ID
     * @return 报名信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Enrollment createEnrollment(Long activityId, Long userId) {
        log.info("创建报名: activityId={}, userId={}", activityId, userId);
        String lockKey = CommonConstants.REDIS_KEY_ENROLLMENT_LOCK + activityId;
        String lockToken = UUID.randomUUID().toString();
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey, lockToken,
                10, TimeUnit.SECONDS);
        if (locked == null || !locked) {
            throw new BusinessException("系统繁忙，请稍后重试");
        }

        boolean lockReleaseRegistered = false;
        try {
            Activity activity = activityMapper.selectById(activityId);
            if (activity == null) {
                throw new BusinessException(ResultCode.ACTIVITY_NOT_EXIST);
            }
            if (ActivityStatus.CANCELED.getCode().equals(activity.getStatus())) {
                throw new BusinessException(ResultCode.ACTIVITY_CANCELED);
            }
            if (ActivityStatus.FINISHED.getCode().equals(activity.getStatus())) {
                throw new BusinessException(ResultCode.ACTIVITY_ENDED);
            }

            LocalDateTime now = LocalDateTime.now();
            validateEnrollmentWindow(activity, now);

            Enrollment existing = enrollmentMapper.selectOne(
                    new LambdaQueryWrapper<Enrollment>()
                            .eq(Enrollment::getActivityId, activityId)
                            .eq(Enrollment::getUserId, userId));
            if (existing != null && !Integer.valueOf(0).equals(existing.getEnrollmentStatus())) {
                if (Integer.valueOf(2).equals(existing.getEnrollmentStatus())
                        || PayStatus.PAID.getCode().equals(existing.getPaymentStatus())) {
                    throw new BusinessException(ResultCode.ENROLLMENT_ALREADY_EXIST);
                }
                if (!isPaymentExpired(existing, now)) {
                    // 待支付记录复用原订单，避免重复占用名额。
                    return existing;
                }

                existing.setEnrollmentStatus(0);
                enrollmentMapper.updateById(existing);
                releaseParticipantSlot(activityId);
            }

            int updated = reserveParticipantSlot(activityId);

            if (updated == 0) {
                throw new BusinessException(ResultCode.ACTIVITY_FULL);
            }

            Enrollment enrollment = existing == null ? new Enrollment() : existing;
            enrollment.setActivityId(activityId);
            enrollment.setUserId(userId);
            enrollment.setPaymentAmountCents(activity.getFeeCents());
            enrollment.setOrderNo(generateOrderNo());
            enrollment.setTransactionId(null);

            // 免费活动直接报名成功
            if (activity.getFeeCents() == null || activity.getFeeCents() == 0L) {
                enrollment.setPaymentStatus(PayStatus.PAID.getCode());
                enrollment.setEnrollmentStatus(1); // 已报名
                log.info("免费活动直接报名成功: enrollmentId={}", enrollment.getId());
            } else {
                enrollment.setPaymentStatus(PayStatus.UNPAID.getCode());
                enrollment.setEnrollmentStatus(1); // 待支付
                log.info("收费活动报名，等待支付: enrollmentId={}", enrollment.getId());
                // 支付下单由控制器在事务提交后发起，避免报名记录回滚后仍产生支付单。
            }

            if (existing == null) {
                enrollmentMapper.insert(enrollment);
            } else {
                enrollmentMapper.update(null,
                        new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Enrollment>()
                                .eq(Enrollment::getId, enrollment.getId())
                                .set(Enrollment::getPaymentAmountCents, enrollment.getPaymentAmountCents())
                                .set(Enrollment::getPaymentStatus, enrollment.getPaymentStatus())
                                .set(Enrollment::getEnrollmentStatus, enrollment.getEnrollmentStatus())
                                .set(Enrollment::getOrderNo, enrollment.getOrderNo())
                                .set(Enrollment::getTransactionId, null));
            }
            eventPublisher.publish(DomainEvent.create(DomainEventTypes.ACTIVITY_ENROLLED,
                    "enrollment", enrollment.getId(), Map.of(
                            "enrollmentId", enrollment.getId(),
                            "activityId", activityId,
                            "userId", userId,
                            "paymentStatus", enrollment.getPaymentStatus())));
            log.info("报名创建成功: enrollmentId={}, activityId={}, userId={}",
                    enrollment.getId(), activityId, userId);

            if (TransactionSynchronizationManager.isSynchronizationActive()) {
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        releaseLock(lockKey, lockToken);
                    }
                });
                lockReleaseRegistered = true;
            }
            return enrollment;

        } finally {
            if (!lockReleaseRegistered) {
                releaseLock(lockKey, lockToken);
            }
        }
    }

    /**
     * 取消报名
     *
     * @param activityId 活动ID
     * @param userId     用户ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelEnrollment(Long activityId, Long userId) {
        log.info("取消报名: activityId={}, userId={}", activityId, userId);

        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_EXIST);
        }
        if (activity.getStartTime() != null && !LocalDateTime.now().isBefore(activity.getStartTime())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "活动开始后不能取消报名");
        }

        // 查找报名记录
        Enrollment enrollment = enrollmentMapper.selectOne(
                new LambdaQueryWrapper<Enrollment>()
                        .eq(Enrollment::getActivityId, activityId)
                        .eq(Enrollment::getUserId, userId)
                        .eq(Enrollment::getEnrollmentStatus, 1)
        );

        if (enrollment == null) {
            throw new BusinessException(ResultCode.ENROLLMENT_NOT_EXIST);
        }
        if (PayStatus.PAID.getCode().equals(enrollment.getPaymentStatus())) {
            throw new BusinessException(ResultCode.REFUND_NOT_ALLOWED, "已支付报名请使用退款申请");
        }

        // 更新报名状态为已取消
        enrollment.setEnrollmentStatus(0);
        enrollmentMapper.updateById(enrollment);

        // 扣减名额
        activityMapper.update(null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Activity>()
                        .eq(Activity::getId, activityId)
                        .gt(Activity::getCurrentParticipants, 0)
                        .setSql("current_participants = current_participants - 1")
        );

        log.info("取消报名成功: enrollmentId={}", enrollment.getId());
    }

    /**
     * 处理微信支付回调
     *
     * @param orderNo       订单号
     * @param transactionId 微信交易号
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handlePaymentCallback(String orderNo, String transactionId) {
        handlePaymentCallback(orderNo, transactionId, null, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handlePaymentCallback(String orderNo, String transactionId,
                                      Long paidAmountCents, String attach) {
        log.info("处理支付回调: orderNo={}, transactionId={}", orderNo, transactionId);

        if (attach != null && !("enrollment:" + orderNo).equals(attach)) {
            throw new BusinessException(ResultCode.PAYMENT_NOTIFY_FAIL, "支付订单附加数据不匹配");
        }

        Enrollment enrollment = enrollmentMapper.selectOne(
                new LambdaQueryWrapper<Enrollment>()
                        .eq(Enrollment::getOrderNo, orderNo)
        );

        if (enrollment == null) {
            throw new BusinessException(ResultCode.PAYMENT_NOTIFY_FAIL, "报名记录不存在");
        }
        if (transactionId == null || transactionId.isBlank()) {
            throw new BusinessException(ResultCode.PAYMENT_NOTIFY_FAIL, "微信交易号缺失");
        }
        if (paidAmountCents != null
                && !paidAmountCents.equals(enrollment.getPaymentAmountCents())) {
            throw new BusinessException(ResultCode.PAYMENT_NOTIFY_FAIL, "支付金额与报名金额不一致");
        }
        if (PayStatus.PAID.getCode().equals(enrollment.getPaymentStatus())) {
            if (transactionId == null || transactionId.equals(enrollment.getTransactionId())) {
                return;
            }
            throw new BusinessException(ResultCode.PAYMENT_NOTIFY_FAIL, "报名已绑定其他支付交易");
        }

        if (Integer.valueOf(0).equals(enrollment.getEnrollmentStatus())) {
            if (paidAmountCents != null && paidAmountCents > 0
                    && wechatPayService != null && wechatPayService.isEnabled()) {
                wechatPayService.refund(enrollment.getOrderNo(), transactionId, paidAmountCents,
                        "ENRREF" + enrollment.getOrderNo(), "报名已取消自动退款");
                return;
            }
            throw new BusinessException(ResultCode.PAYMENT_NOTIFY_FAIL, "报名已取消，拒绝确认支付");
        }

        int updated = enrollmentMapper.update(null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Enrollment>()
                        .eq(Enrollment::getId, enrollment.getId())
                        .eq(Enrollment::getPaymentStatus, PayStatus.UNPAID.getCode())
                        .ne(Enrollment::getEnrollmentStatus, 0)
                        .set(Enrollment::getPaymentStatus, PayStatus.PAID.getCode())
                        .set(Enrollment::getTransactionId, transactionId));
        if (updated != 1) {
            Enrollment latest = enrollmentMapper.selectById(enrollment.getId());
            if (latest != null && PayStatus.PAID.getCode().equals(latest.getPaymentStatus())
                    && transactionId.equals(latest.getTransactionId())) {
                return;
            }
            throw new BusinessException(ResultCode.PAYMENT_NOTIFY_FAIL, "报名支付状态已发生变化");
        }

        log.info("支付回调处理成功: enrollmentId={}", enrollment.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int closeExpiredUnpaidEnrollments(LocalDateTime cutoff) {
        java.util.List<Enrollment> expired = enrollmentMapper.selectList(
                new LambdaQueryWrapper<Enrollment>()
                        .eq(Enrollment::getPaymentStatus, PayStatus.UNPAID.getCode())
                        .eq(Enrollment::getEnrollmentStatus, 1)
                        .apply("COALESCE(update_time, create_time) < {0}", cutoff));
        int closed = 0;
        for (Enrollment enrollment : expired) {
            int updated = enrollmentMapper.update(null,
                    new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Enrollment>()
                            .eq(Enrollment::getId, enrollment.getId())
                            .eq(Enrollment::getPaymentStatus, PayStatus.UNPAID.getCode())
                            .eq(Enrollment::getEnrollmentStatus, 1)
                            .set(Enrollment::getEnrollmentStatus, 0));
            if (updated == 1) {
                releaseParticipantSlot(enrollment.getActivityId());
                closed++;
            }
        }
        return closed;
    }

    /**
     * 活动退款
     * 活动开始前48小时可退款
     *
     * @param activityId 活动ID
     * @param userId     用户ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refund(Long activityId, Long userId) {
        log.info("活动退款: activityId={}, userId={}", activityId, userId);

        // 检查活动开始时间，是否在48小时退款窗口内
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_EXIST);
        }

        // 计算距活动开始的小时数
        if (activity.getStartTime() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "活动开始时间未配置，暂不可退款");
        }
        long hoursBefore = java.time.Duration.between(LocalDateTime.now(), activity.getStartTime()).toHours();
        if (hoursBefore < CommonConstants.ACTIVITY_REFUND_HOURS) {
            throw new BusinessException("活动开始前48小时内不可退款");
        }

        // 查找报名记录
        Enrollment enrollment = enrollmentMapper.selectOne(
                new LambdaQueryWrapper<Enrollment>()
                        .eq(Enrollment::getActivityId, activityId)
                        .eq(Enrollment::getUserId, userId)
                        .eq(Enrollment::getEnrollmentStatus, 1)
        );

        if (enrollment == null) {
            throw new BusinessException(ResultCode.ENROLLMENT_NOT_EXIST);
        }

        // 只有已支付的才能退款
        if (!PayStatus.PAID.getCode().equals(enrollment.getPaymentStatus())) {
            throw new BusinessException("未支付的报名无需退款");
        }

        long refundAmount = enrollment.getPaymentAmountCents() == null
                ? 0L : enrollment.getPaymentAmountCents();
        if (refundAmount > 0) {
            if (wechatPayService == null || !wechatPayService.isEnabled()) {
                throw new BusinessException(ResultCode.REFUND_FAIL, "微信退款未配置");
            }
            wechatPayService.refund(enrollment.getOrderNo(), enrollment.getTransactionId(),
                    refundAmount, "ENRREF" + enrollment.getOrderNo(), "活动报名退款");
        }

        // 更新报名状态为已取消
        enrollment.setEnrollmentStatus(0);
        enrollmentMapper.updateById(enrollment);

        // 扣减名额
        activityMapper.update(null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Activity>()
                        .eq(Activity::getId, activityId)
                        .gt(Activity::getCurrentParticipants, 0)
                        .setSql("current_participants = current_participants - 1")
        );

        log.info("退款资格校验完成: enrollmentId={}, orderNo={}",
                enrollment.getId(), enrollment.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeRefundByOrderNo(String orderNo, Long refundAmountCents) {
        Enrollment enrollment = enrollmentMapper.selectOne(new LambdaQueryWrapper<Enrollment>()
                .eq(Enrollment::getOrderNo, orderNo));
        if (enrollment == null) {
            throw new BusinessException(ResultCode.ENROLLMENT_NOT_EXIST);
        }
        if (refundAmountCents == null
                || !refundAmountCents.equals(enrollment.getPaymentAmountCents())) {
            throw new BusinessException(ResultCode.REFUND_FAIL, "报名退款金额不一致");
        }
        if (PayStatus.REFUNDED.getCode().equals(enrollment.getPaymentStatus())) {
            return;
        }
        enrollment.setPaymentStatus(PayStatus.REFUNDED.getCode());
        enrollment.setEnrollmentStatus(0);
        enrollmentMapper.updateById(enrollment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refundAllForCanceledActivity(Long activityId) {
        List<Enrollment> enrollments = enrollmentMapper.selectList(
                new LambdaQueryWrapper<Enrollment>()
                        .eq(Enrollment::getActivityId, activityId)
                        .ne(Enrollment::getEnrollmentStatus, 0)
                        .ne(Enrollment::getPaymentStatus, PayStatus.REFUNDED.getCode()));
        for (Enrollment enrollment : enrollments) {
            if (!PayStatus.PAID.getCode().equals(enrollment.getPaymentStatus())) {
                enrollment.setEnrollmentStatus(0);
                enrollmentMapper.updateById(enrollment);
                continue;
            }

            long refundAmount = enrollment.getPaymentAmountCents() == null
                    ? 0L : enrollment.getPaymentAmountCents();
            try {
                if (refundAmount > 0) {
                    if (wechatPayService == null || !wechatPayService.isEnabled()) {
                        throw new BusinessException(ResultCode.REFUND_FAIL, "微信退款未配置");
                    }
                    wechatPayService.refund(enrollment.getOrderNo(), enrollment.getTransactionId(),
                            refundAmount, "ENRREF" + enrollment.getOrderNo(), "商家取消活动自动退款");
                } else {
                    enrollment.setPaymentStatus(PayStatus.REFUNDED.getCode());
                }
                enrollment.setEnrollmentStatus(0);
                enrollmentMapper.updateById(enrollment);
            } catch (Exception exception) {
                log.error("活动取消自动退款失败，可重复取消活动重试: activityId={}, enrollmentId={}",
                        activityId, enrollment.getId(), exception);
            }
        }
        activityMapper.update(null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Activity>()
                        .eq(Activity::getId, activityId)
                        .set(Activity::getCurrentParticipants, 0));
    }

    private void validateEnrollmentWindow(Activity activity, LocalDateTime now) {
        if (activity.getEnrollStartTime() != null && now.isBefore(activity.getEnrollStartTime())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "报名尚未开始");
        }
        if (activity.getEnrollEndTime() != null && !now.isBefore(activity.getEnrollEndTime())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "报名已截止");
        }
    }

    private boolean isPaymentExpired(Enrollment enrollment, LocalDateTime now) {
        LocalDateTime reference = enrollment.getUpdateTime() == null
                ? enrollment.getCreateTime() : enrollment.getUpdateTime();
        return reference != null
                && !now.isBefore(reference.plusMinutes(CommonConstants.ENROLLMENT_PAYMENT_TIMEOUT_MINUTES));
    }

    private int reserveParticipantSlot(Long activityId) {
        return activityMapper.update(null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Activity>()
                        .eq(Activity::getId, activityId)
                        .and(wrapper -> wrapper.eq(Activity::getMaxParticipants, 0)
                                .or(nested -> nested.gt(Activity::getMaxParticipants, 0)
                                        .apply("current_participants < max_participants")))
                        .setSql("current_participants = current_participants + 1"));
    }

    private void releaseParticipantSlot(Long activityId) {
        activityMapper.update(null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Activity>()
                        .eq(Activity::getId, activityId)
                        .gt(Activity::getCurrentParticipants, 0)
                        .setSql("current_participants = current_participants - 1"));
    }

    private void releaseLock(String lockKey, String lockToken) {
        if (redisTemplate != null) {
            redisTemplate.execute(RELEASE_LOCK_SCRIPT,
                    java.util.Collections.singletonList(lockKey), lockToken);
        }
    }

    /**
     * 根据用户ID和活动ID查询报名记录
     *
     * @param userId     用户ID
     * @param activityId 活动ID
     * @return 报名记录
     */
    @Override
    public Enrollment getByUserAndActivity(Long userId, Long activityId) {
        return enrollmentMapper.selectOne(
                new LambdaQueryWrapper<Enrollment>()
                        .eq(Enrollment::getActivityId, activityId)
                        .eq(Enrollment::getUserId, userId)
                        .ne(Enrollment::getEnrollmentStatus, 0)
        );
    }

    /**
     * 生成订单号
     *
     * @return 订单号
     */
    private String generateOrderNo() {
        return "ENR" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }
}
