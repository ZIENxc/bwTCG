package com.tcg.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.tcg.activity.mapper.ActivityMapper;
import com.tcg.activity.mapper.EnrollmentMapper;
import com.tcg.common.entity.Activity;
import com.tcg.common.entity.Enrollment;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EnrollmentServiceImplTest {

    @Test
    void cancelEnrollmentMarksRegistrationCanceledAndReleasesCapacity() {
        ActivityMapper activityMapper = mock(ActivityMapper.class);
        EnrollmentMapper enrollmentMapper = mock(EnrollmentMapper.class);
        EnrollmentServiceImpl service = new EnrollmentServiceImpl(
                activityMapper, enrollmentMapper, null, null);
        Activity activity = new Activity();
        activity.setId(11L);
        activity.setStartTime(LocalDateTime.now().plusDays(1));
        when(activityMapper.selectById(11L)).thenReturn(activity);
        Enrollment enrollment = new Enrollment();
        enrollment.setId(21L);
        enrollment.setEnrollmentStatus(1);
        when(enrollmentMapper.selectOne(any())).thenReturn(enrollment);

        service.cancelEnrollment(11L, 31L);

        assertEquals(0, enrollment.getEnrollmentStatus());
        verify(enrollmentMapper).updateById(enrollment);
        verify(activityMapper).update(
                org.mockito.ArgumentMatchers.<Activity>isNull(),
                org.mockito.ArgumentMatchers.<Wrapper<Activity>>any());
    }
}
