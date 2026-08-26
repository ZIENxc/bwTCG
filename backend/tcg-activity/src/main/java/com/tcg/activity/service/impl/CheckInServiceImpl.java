package com.tcg.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tcg.activity.mapper.ActivityMapper;
import com.tcg.activity.mapper.CheckInMapper;
import com.tcg.activity.mapper.EnrollmentMapper;
import com.tcg.activity.mapper.PointsRecordMapper;
import com.tcg.activity.mapper.PointsRuleMapper;
import com.tcg.activity.service.CheckInService;
import com.tcg.common.constant.CommonConstants;
import com.tcg.common.entity.Activity;
import com.tcg.common.entity.CheckIn;
import com.tcg.common.entity.Enrollment;
import com.tcg.common.entity.PointsRecord;
import com.tcg.common.entity.PointsRule;
import com.tcg.common.entity.User;
import com.tcg.common.enums.ActivityStatus;
import com.tcg.common.enums.PointsSourceType;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.messaging.DomainEvent;
import com.tcg.common.messaging.DomainEventPublisher;
import com.tcg.common.messaging.DomainEventTypes;
import com.tcg.common.result.ResultCode;
import com.tcg.common.util.LocationUtil;
import com.tcg.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 签到服务实现类
 * 实现签到核销业务逻辑，包含位置和时间校验
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CheckInServiceImpl implements CheckInService {

    private final CheckInMapper checkInMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final ActivityMapper activityMapper;
    private final PointsRecordMapper pointsRecordMapper;
    private final UserMapper userMapper;
    private final DomainEventPublisher eventPublisher;

    /** 规则表在早期环境可能尚未接入，保留活动字段作为兼容兜底。 */
    @Autowired(required = false)
    private PointsRuleMapper pointsRuleMapper;

    @Value("${tcg.points.default-expire-days:365}")
    private int defaultPointsExpireDays = CommonConstants.DEFAULT_POINTS_EXPIRE_DAYS;

    /**
     * 扫码签到
     * 1. 检查报名状态
     * 2. 校验签到时间窗口
     * 3. 校验签到位置
     * 4. 创建签到记录
     *
     * @param enrollmentId 报名ID
     * @param userId       用户ID
     * @param latitude     用户纬度
     * @param longitude    用户经度
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void scanCheckIn(Long enrollmentId, Long userId, Double latitude, Double longitude) {
        log.info("扫码签到: enrollmentId={}, userId={}", enrollmentId, userId);

        // 1. 查询报名记录
        Enrollment enrollment = enrollmentMapper.selectById(enrollmentId);
        if (enrollment == null) {
            throw new BusinessException(ResultCode.ENROLLMENT_NOT_EXIST);
        }
        if (!userId.equals(enrollment.getUserId())) {
            throw new BusinessException(ResultCode.ENROLLMENT_NOT_EXIST);
        }
        requireActive(enrollment);
        requirePaid(enrollment);

        // 检查是否已签到
        CheckIn existing = checkInMapper.selectOne(
                new LambdaQueryWrapper<CheckIn>()
                        .eq(CheckIn::getEnrollmentId, enrollmentId)
                        .eq(CheckIn::getStatus, 1)
        );
        if (existing != null) {
            throw new BusinessException(ResultCode.CHECKIN_ALREADY_DONE);
        }

        // 2. 获取活动信息并校验时间
        Activity activity = activityMapper.selectById(enrollment.getActivityId());
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_EXIST);
        }
        if (ActivityStatus.CANCELED.getCode().equals(activity.getStatus())) {
            throw new BusinessException(ResultCode.ACTIVITY_CANCELED);
        }
        if (ActivityStatus.FINISHED.getCode().equals(activity.getStatus())) {
            throw new BusinessException(ResultCode.ACTIVITY_ENDED);
        }
        if (activity.getStartTime() == null || activity.getEndTime() == null) {
            throw new BusinessException(ResultCode.CHECKIN_TIME_INVALID);
        }

        // 校验签到时间窗口（活动开始前1小时至活动结束）
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime checkinStart = activity.getStartTime().minusHours(CommonConstants.CHECKIN_BEFORE_HOURS);
        if (now.isBefore(checkinStart) || now.isAfter(activity.getEndTime())) {
            throw new BusinessException(ResultCode.CHECKIN_TIME_INVALID);
        }

        // 3. 校验签到位置（500米阈值）
        validateCoordinates(latitude, longitude, activity);
        double distance = LocationUtil.calculateDistance(latitude, longitude,
                activity.getLatitude(), activity.getLongitude());
        if (distance > CommonConstants.CHECKIN_DISTANCE_METERS) {
            throw new BusinessException(ResultCode.CHECKIN_LOCATION_INVALID);
        }

        // 4. 创建签到记录
        CheckIn checkIn = new CheckIn();
        checkIn.setEnrollmentId(enrollmentId);
        checkIn.setUserId(userId);
        checkIn.setActivityId(activity.getId());
        checkIn.setCheckinType(1); // 扫码
        checkIn.setLatitude(latitude);
        checkIn.setLongitude(longitude);
        checkIn.setDistance(distance);
        checkIn.setStatus(1); // 签到成功

        insertCheckIn(checkIn);

        // 更新报名状态为已签到
        enrollment.setEnrollmentStatus(2);
        enrollmentMapper.updateById(enrollment);

        grantCheckInPoints(activity, checkIn);

        publishCheckInEvent(checkIn);

        log.info("扫码签到成功: checkInId={}, distance={}米", checkIn.getId(), distance);
    }

    /**
     * 手动签到（商家操作）
     *
     * @param activityId 活动ID
     * @param userId     用户ID
     * @param latitude   用户纬度
     * @param longitude  用户经度
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void manualCheckIn(Long activityId, Long userId, Double latitude, Double longitude) {
        log.info("手动签到: activityId={}, userId={}", activityId, userId);

        // 查询报名记录
        Enrollment enrollment = enrollmentMapper.selectOne(
                new LambdaQueryWrapper<Enrollment>()
                        .eq(Enrollment::getActivityId, activityId)
                        .eq(Enrollment::getUserId, userId)
                        .ne(Enrollment::getEnrollmentStatus, 0)
        );

        if (enrollment == null) {
            throw new BusinessException(ResultCode.ENROLLMENT_NOT_EXIST);
        }

        // 检查是否已签到
        CheckIn existing = checkInMapper.selectOne(
                new LambdaQueryWrapper<CheckIn>()
                        .eq(CheckIn::getEnrollmentId, enrollment.getId())
                        .eq(CheckIn::getStatus, 1)
        );
        if (existing != null) {
            throw new BusinessException(ResultCode.CHECKIN_ALREADY_DONE);
        }
        requirePaid(enrollment);

        // 校验位置
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_EXIST);
        }
        validateCoordinates(latitude, longitude, activity);
        double distance = LocationUtil.calculateDistance(latitude, longitude,
                activity.getLatitude(), activity.getLongitude());
        if (distance > CommonConstants.CHECKIN_DISTANCE_METERS) {
            throw new BusinessException(ResultCode.CHECKIN_LOCATION_INVALID);
        }

        // 创建签到记录
        CheckIn checkIn = new CheckIn();
        checkIn.setEnrollmentId(enrollment.getId());
        checkIn.setUserId(userId);
        checkIn.setActivityId(activityId);
        checkIn.setCheckinType(2); // 手动
        checkIn.setLatitude(latitude);
        checkIn.setLongitude(longitude);
        checkIn.setDistance(distance);
        checkIn.setStatus(1);

        insertCheckIn(checkIn);

        // 更新报名状态
        enrollment.setEnrollmentStatus(2);
        enrollmentMapper.updateById(enrollment);

        grantCheckInPoints(activity, checkIn);

        publishCheckInEvent(checkIn);

        log.info("手动签到成功: checkInId={}, distance={}米", checkIn.getId(), distance);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void merchantCheckIn(Long enrollmentId) {
        Enrollment enrollment = requireEnrollment(enrollmentId);
        requirePaid(enrollment);
        ensureNotCheckedIn(enrollmentId);
        Activity activity = requireActivity(enrollment.getActivityId());

        CheckIn checkIn = createCheckIn(enrollment, activity, 2, null, null, null);
        grantCheckInPoints(activity, checkIn);
        publishCheckInEvent(checkIn);
        log.info("商家核销成功: enrollmentId={}, checkInId={}", enrollmentId, checkIn.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revokeCheckIn(Long enrollmentId) {
        Enrollment enrollment = requireEnrollment(enrollmentId);
        CheckIn checkIn = checkInMapper.selectOne(new LambdaQueryWrapper<CheckIn>()
                .eq(CheckIn::getEnrollmentId, enrollmentId)
                .eq(CheckIn::getStatus, 1));
        if (checkIn == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "签到记录不存在或已撤销");
        }

        reverseCheckInPoints(checkIn);
        checkIn.setStatus(0);
        checkInMapper.updateById(checkIn);
        enrollment.setEnrollmentStatus(1);
        enrollmentMapper.updateById(enrollment);
        log.info("撤销签到成功: enrollmentId={}, checkInId={}", enrollmentId, checkIn.getId());
    }

    /**
     * 根据报名ID查询签到记录
     *
     * @param enrollmentId 报名ID
     * @return 签到记录
     */
    @Override
    public CheckIn getByEnrollmentId(Long enrollmentId) {
        return checkInMapper.selectOne(
                new LambdaQueryWrapper<CheckIn>()
                        .eq(CheckIn::getEnrollmentId, enrollmentId)
                        .eq(CheckIn::getStatus, 1)
        );
    }

    private Enrollment requireEnrollment(Long enrollmentId) {
        Enrollment enrollment = enrollmentMapper.selectById(enrollmentId);
        if (enrollment == null || Integer.valueOf(0).equals(enrollment.getEnrollmentStatus())) {
            throw new BusinessException(ResultCode.ENROLLMENT_NOT_EXIST);
        }
        return enrollment;
    }

    private void requirePaid(Enrollment enrollment) {
        if (enrollment.getPaymentStatus() == null
                || enrollment.getPaymentStatus().intValue() != 1) {
            throw new BusinessException(ResultCode.PAYMENT_FAIL, "请先完成报名支付");
        }
    }

    private void requireActive(Enrollment enrollment) {
        if (enrollment.getEnrollmentStatus() == null
                || Integer.valueOf(0).equals(enrollment.getEnrollmentStatus())) {
            throw new BusinessException(ResultCode.ENROLLMENT_NOT_EXIST);
        }
    }

    private Activity requireActivity(Long activityId) {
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
        return activity;
    }

    private void ensureNotCheckedIn(Long enrollmentId) {
        CheckIn existing = checkInMapper.selectOne(new LambdaQueryWrapper<CheckIn>()
                .eq(CheckIn::getEnrollmentId, enrollmentId)
                .eq(CheckIn::getStatus, 1));
        if (existing != null) {
            throw new BusinessException(ResultCode.CHECKIN_ALREADY_DONE);
        }
    }

    private CheckIn createCheckIn(Enrollment enrollment, Activity activity, Integer type,
                                  Double latitude, Double longitude, Double distance) {
        CheckIn checkIn = new CheckIn();
        checkIn.setEnrollmentId(enrollment.getId());
        checkIn.setUserId(enrollment.getUserId());
        checkIn.setActivityId(activity.getId());
        checkIn.setCheckinType(type);
        checkIn.setLatitude(latitude);
        checkIn.setLongitude(longitude);
        checkIn.setDistance(distance);
        checkIn.setStatus(1);
        insertCheckIn(checkIn);

        enrollment.setEnrollmentStatus(2);
        enrollmentMapper.updateById(enrollment);
        return checkIn;
    }

    private void insertCheckIn(CheckIn checkIn) {
        try {
            checkInMapper.insert(checkIn);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ResultCode.CHECKIN_ALREADY_DONE);
        }
    }

    private void publishCheckInEvent(CheckIn checkIn) {
        eventPublisher.publish(DomainEvent.create(DomainEventTypes.ACTIVITY_CHECKED_IN,
                "check-in", checkIn.getId(), Map.of(
                        "checkInId", checkIn.getId(),
                        "enrollmentId", checkIn.getEnrollmentId(),
                        "activityId", checkIn.getActivityId(),
                        "userId", checkIn.getUserId(),
                        "checkInType", checkIn.getCheckinType())));
    }

    private void grantCheckInPoints(Activity activity, CheckIn checkIn) {
        Integer points = resolveCheckInPoints(activity, checkIn.getUserId());
        if (points == null || points <= 0) {
            return;
        }

        if (userMapper.incrementPoints(checkIn.getUserId(), points) != 1) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        User user = userMapper.selectById(checkIn.getUserId());

        PointsRecord record = new PointsRecord();
        record.setUserId(checkIn.getUserId());
        record.setPoints(points);
        record.setSourceType(PointsSourceType.CHECK_IN.getCode());
        record.setSourceId(checkIn.getId());
        record.setDescription("签到成功:" + activity.getTitle());
        record.setBalanceAfter(user.getAvailablePoints());
        record.setExpireTime(resolvePointsExpireTime());
        record.setExpired(0);
        pointsRecordMapper.insert(record);
    }

    private Integer resolveCheckInPoints(Activity activity, Long userId) {
        Integer points = activity.getCheckInPoints();
        if (pointsRuleMapper == null || activity.getMerchantId() == null) {
            return points;
        }

        PointsRule rule = pointsRuleMapper.selectOne(new LambdaQueryWrapper<PointsRule>()
                .eq(PointsRule::getMerchantId, activity.getMerchantId())
                .eq(PointsRule::getSourceType, PointsSourceType.CHECK_IN.getCode())
                .eq(PointsRule::getStatus, 1)
                .orderByDesc(PointsRule::getId)
                .last("LIMIT 1"));
        if (rule == null) {
            return points;
        }

        points = rule.getPoints();
        if (points == null || points <= 0) {
            return 0;
        }
        if (rule.getDailyLimit() != null && rule.getDailyLimit() > 0) {
            int earnedToday = pointsRecordMapper.sumDailyPointsByType(
                    userId, PointsSourceType.CHECK_IN.getCode(), LocalDate.now());
            if (earnedToday >= rule.getDailyLimit()
                    || earnedToday + points > rule.getDailyLimit()) {
                return 0;
            }
        }
        return points;
    }

    private LocalDateTime resolvePointsExpireTime() {
        if (defaultPointsExpireDays <= 0) {
            return LocalDateTime.of(9999, 12, 31, 23, 59, 59);
        }
        return LocalDateTime.now().plusDays(defaultPointsExpireDays);
    }

    private void validateCoordinates(Double latitude, Double longitude, Activity activity) {
        if (latitude == null || longitude == null || activity.getLatitude() == null
                || activity.getLongitude() == null
                || !Double.isFinite(latitude) || !Double.isFinite(longitude)
                || !Double.isFinite(activity.getLatitude()) || !Double.isFinite(activity.getLongitude())
                || latitude < -90D || latitude > 90D
                || activity.getLatitude() < -90D || activity.getLatitude() > 90D
                || longitude < -180D || longitude > 180D
                || activity.getLongitude() < -180D || activity.getLongitude() > 180D) {
            throw new BusinessException(ResultCode.CHECKIN_LOCATION_INVALID);
        }
    }

    private void reverseCheckInPoints(CheckIn checkIn) {
        PointsRecord granted = pointsRecordMapper.selectOne(new LambdaQueryWrapper<PointsRecord>()
                .eq(PointsRecord::getUserId, checkIn.getUserId())
                .eq(PointsRecord::getSourceType, PointsSourceType.CHECK_IN.getCode())
                .eq(PointsRecord::getSourceId, checkIn.getId()));
        if (granted == null || granted.getPoints() == null || granted.getPoints() <= 0
                || Integer.valueOf(1).equals(granted.getExpired())) {
            return;
        }

        PointsRecord reversed = pointsRecordMapper.selectOne(new LambdaQueryWrapper<PointsRecord>()
                .eq(PointsRecord::getUserId, checkIn.getUserId())
                .eq(PointsRecord::getSourceType, PointsSourceType.CHECK_IN_REVERSAL.getCode())
                .eq(PointsRecord::getSourceId, checkIn.getId()));
        if (reversed != null) {
            return;
        }

        int adjustment = -granted.getPoints();
        if (userMapper.adjustPoints(checkIn.getUserId(), adjustment) != 1) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        // 标记原始赠送记录已被冲正，避免后续过期任务再次扣减同一笔积分。
        granted.setExpired(1);
        pointsRecordMapper.updateById(granted);
        User user = userMapper.selectById(checkIn.getUserId());

        PointsRecord record = new PointsRecord();
        record.setUserId(checkIn.getUserId());
        record.setPoints(adjustment);
        record.setSourceType(PointsSourceType.CHECK_IN_REVERSAL.getCode());
        record.setSourceId(checkIn.getId());
        record.setDescription("撤销签到积分冲正");
        record.setBalanceAfter(user.getAvailablePoints());
        pointsRecordMapper.insert(record);
    }
}
