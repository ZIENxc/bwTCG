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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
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

            Enrollment existing = enrollmentMapper.selectOne(
                    new LambdaQueryWrapper<Enrollment>()
                            .eq(Enrollment::getActivityId, activityId)
                            .eq(Enrollment::getUserId, userId));
            if (existing != null && !Integer.valueOf(0).equals(existing.getEnrollmentStatus())
                    && PayStatus.PAID.getCode().equals(existing.getPaymentStatus())) {
                throw new BusinessException(ResultCode.ENROLLMENT_ALREADY_EXIST);
            }

            int updated = activityMapper.update(null,
                    new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Activity>()
                            .eq(Activity::getId, activityId)
                            .and(wrapper -> wrapper.eq(Activity::getMaxParticipants, 0)
                                    .or(nested -> nested.gt(Activity::getMaxParticipants, 0)
                                            .apply("current_participants < max_participants")))
                            .setSql("current_participants = current_participants + 1")
            );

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
                // 注意：这里应该调用微信支付下单接口，获取支付链接
                // 实际实现中需要调用微信支付API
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

            return enrollment;

        } finally {
            redisTemplate.execute(RELEASE_LOCK_SCRIPT,
                    Collections.singletonList(lockKey), lockToken);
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
        log.info("处理支付回调: orderNo={}, transactionId={}", orderNo, transactionId);

        Enrollment enrollment = enrollmentMapper.selectOne(
                new LambdaQueryWrapper<Enrollment>()
                        .eq(Enrollment::getOrderNo, orderNo)
        );

        if (enrollment == null) {
            log.warn("报名记录不存在: orderNo={}", orderNo);
            return;
        }

        // 更新支付状态
        enrollment.setPaymentStatus(PayStatus.PAID.getCode());
        enrollment.setTransactionId(transactionId);
        enrollmentMapper.updateById(enrollment);

        log.info("支付回调处理成功: enrollmentId={}", enrollment.getId());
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
        if (!enrollment.getPaymentStatus().equals(PayStatus.PAID.getCode())) {
            throw new BusinessException("未支付的报名无需退款");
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

        // 注意：实际项目中需要调用微信退款API
        log.info("退款处理成功（需调用微信退款API）: enrollmentId={}", enrollment.getId());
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
