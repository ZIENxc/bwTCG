package com.tcg.activity.service;

import com.tcg.activity.mapper.ActivityMapper;
import com.tcg.activity.mapper.EnrollmentMapper;
import com.tcg.activity.vo.CheckinActivityVO;
import com.tcg.common.entity.Activity;
import com.tcg.common.entity.Enrollment;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CheckinActivityServiceTest {

    private final EnrollmentMapper enrollmentMapper = mock(EnrollmentMapper.class);
    private final ActivityMapper activityMapper = mock(ActivityMapper.class);
    private final CheckinActivityService service = new CheckinActivityService(
            enrollmentMapper, activityMapper);

    @Test
    void listUserActivitiesReturnsOnlyPaidActiveTournamentEnrollments() {
        Enrollment eligibleEnrollment = enrollment(11L, 101L, 1);
        Enrollment checkedInEnrollment = enrollment(12L, 102L, 2);
        Enrollment lotteryEnrollment = enrollment(13L, 103L, 1);
        Enrollment upcomingEnrollment = enrollment(14L, 104L, 1);
        when(enrollmentMapper.selectList(any())).thenReturn(List.of(
                eligibleEnrollment, checkedInEnrollment, lotteryEnrollment, upcomingEnrollment));

        Activity eligibleActivity = activity(101L, 1, 2, LocalDateTime.now().plusHours(2));
        Activity checkedInActivity = activity(102L, 1, 2, LocalDateTime.now().plusHours(3));
        Activity lotteryActivity = activity(103L, 2, 1, LocalDateTime.now().plusDays(1));
        Activity upcomingActivity = activity(104L, 1, 1, LocalDateTime.now().plusHours(5));
        when(activityMapper.selectBatchIds(any())).thenReturn(List.of(
                eligibleActivity, checkedInActivity, lotteryActivity, upcomingActivity));

        List<CheckinActivityVO> result = service.listUserActivities(7L);

        assertEquals(2, result.size());
        assertEquals(101L, result.get(0).getActivityId());
        assertEquals(0, result.get(0).getCheckinStatus());
        assertEquals(102L, result.get(1).getActivityId());
        assertEquals(1, result.get(1).getCheckinStatus());
    }

    @Test
    void listUserActivitiesSkipsActivityQueryWhenUserHasNoEnrollment() {
        when(enrollmentMapper.selectList(any())).thenReturn(List.of());

        List<CheckinActivityVO> result = service.listUserActivities(7L);

        assertTrue(result.isEmpty());
        verify(activityMapper, never()).selectBatchIds(any());
    }

    private Enrollment enrollment(Long id, Long activityId, Integer status) {
        Enrollment enrollment = new Enrollment();
        enrollment.setId(id);
        enrollment.setActivityId(activityId);
        enrollment.setEnrollmentStatus(status);
        enrollment.setPaymentStatus(1);
        return enrollment;
    }

    private Activity activity(Long id, Integer type, Integer status, LocalDateTime endTime) {
        Activity activity = new Activity();
        activity.setId(id);
        activity.setType(type);
        activity.setStatus(status);
        activity.setTitle("活动" + id);
        activity.setStartTime(endTime.minusHours(2));
        activity.setEndTime(endTime);
        return activity;
    }
}
