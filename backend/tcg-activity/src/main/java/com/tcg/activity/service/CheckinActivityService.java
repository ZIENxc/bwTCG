package com.tcg.activity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tcg.activity.mapper.ActivityMapper;
import com.tcg.activity.mapper.EnrollmentMapper;
import com.tcg.activity.vo.CheckinActivityVO;
import com.tcg.common.constant.CommonConstants;
import com.tcg.common.entity.Activity;
import com.tcg.common.entity.Enrollment;
import com.tcg.common.enums.ActivityStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 查询用户当前可进入的签到活动。 */
@Service
@RequiredArgsConstructor
public class CheckinActivityService {

    private final EnrollmentMapper enrollmentMapper;
    private final ActivityMapper activityMapper;

    /**
     * 查询用户已付款且处于签到时段的赛事报名。
     *
     * @param userId 用户ID
     * @return 可进入的签到活动
     */
    public List<CheckinActivityVO> listUserActivities(Long userId) {
        List<Enrollment> enrollments = enrollmentMapper.selectList(
                new LambdaQueryWrapper<Enrollment>()
                        .eq(Enrollment::getUserId, userId)
                        .eq(Enrollment::getPaymentStatus, 1)
                        .ne(Enrollment::getEnrollmentStatus, 0)
                        .orderByDesc(Enrollment::getCreateTime));
        if (enrollments.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> activityIds = enrollments.stream()
                .map(Enrollment::getActivityId)
                .distinct()
                .toList();
        Map<Long, Activity> activityMap = activityMapper.selectBatchIds(activityIds).stream()
                .collect(Collectors.toMap(Activity::getId, Function.identity(),
                        (first, second) -> first, LinkedHashMap::new));
        LocalDateTime now = LocalDateTime.now();
        return enrollments.stream()
                .map(enrollment -> toResult(enrollment, activityMap.get(enrollment.getActivityId()), now))
                .filter(Objects::nonNull)
                .toList();
    }

    private CheckinActivityVO toResult(Enrollment enrollment, Activity activity, LocalDateTime now) {
        if (activity == null || !Integer.valueOf(1).equals(activity.getType())
                || ActivityStatus.CANCELED.getCode().equals(activity.getStatus())
                || ActivityStatus.FINISHED.getCode().equals(activity.getStatus())
                || activity.getStartTime() == null || activity.getEndTime() == null
                || now.isBefore(activity.getStartTime().minusHours(CommonConstants.CHECKIN_BEFORE_HOURS))
                || now.isAfter(activity.getEndTime())) {
            return null;
        }
        CheckinActivityVO result = new CheckinActivityVO();
        result.setActivityId(activity.getId());
        result.setTitle(activity.getTitle());
        result.setStartTime(activity.getStartTime());
        result.setEndTime(activity.getEndTime());
        result.setAddress(activity.getAddress());
        result.setCheckinStatus(Integer.valueOf(2).equals(enrollment.getEnrollmentStatus()) ? 1 : 0);
        return result;
    }
}
