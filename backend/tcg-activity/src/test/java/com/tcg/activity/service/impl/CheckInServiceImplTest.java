package com.tcg.activity.service.impl;

import com.tcg.activity.mapper.ActivityMapper;
import com.tcg.activity.mapper.CheckInMapper;
import com.tcg.activity.mapper.EnrollmentMapper;
import com.tcg.activity.mapper.PointsRecordMapper;
import com.tcg.common.entity.Activity;
import com.tcg.common.entity.CheckIn;
import com.tcg.common.entity.Enrollment;
import com.tcg.common.entity.PointsRecord;
import com.tcg.common.entity.User;
import com.tcg.common.enums.PointsSourceType;
import com.tcg.common.messaging.DomainEventPublisher;
import com.tcg.user.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CheckInServiceImplTest {

    @Test
    void manualCheckInGrantsConfiguredPointsAndCreatesRecord() {
        CheckInMapper checkInMapper = mock(CheckInMapper.class);
        EnrollmentMapper enrollmentMapper = mock(EnrollmentMapper.class);
        ActivityMapper activityMapper = mock(ActivityMapper.class);
        PointsRecordMapper pointsRecordMapper = mock(PointsRecordMapper.class);
        UserMapper userMapper = mock(UserMapper.class);
        DomainEventPublisher eventPublisher = mock(DomainEventPublisher.class);
        CheckInServiceImpl service = new CheckInServiceImpl(checkInMapper, enrollmentMapper,
                activityMapper, pointsRecordMapper, userMapper, eventPublisher);

        Enrollment enrollment = new Enrollment();
        enrollment.setId(21L);
        enrollment.setActivityId(11L);
        enrollment.setUserId(31L);
        enrollment.setPaymentStatus(1);
        when(enrollmentMapper.selectOne(any())).thenReturn(enrollment);
        when(checkInMapper.selectOne(any())).thenReturn(null);

        Activity activity = new Activity();
        activity.setId(11L);
        activity.setTitle("周末赛");
        activity.setLatitude(0D);
        activity.setLongitude(0D);
        activity.setCheckInPoints(15);
        when(activityMapper.selectById(11L)).thenReturn(activity);
        doAnswer(invocation -> {
            CheckIn checkIn = invocation.getArgument(0);
            checkIn.setId(41L);
            return 1;
        }).when(checkInMapper).insert(any(CheckIn.class));
        when(userMapper.incrementPoints(31L, 15)).thenReturn(1);
        User user = new User();
        user.setAvailablePoints(115);
        when(userMapper.selectById(31L)).thenReturn(user);

        service.manualCheckIn(11L, 31L, 0D, 0D);

        verify(userMapper).incrementPoints(31L, 15);
        ArgumentCaptor<PointsRecord> captor = ArgumentCaptor.forClass(PointsRecord.class);
        verify(pointsRecordMapper).insert(captor.capture());
        PointsRecord record = captor.getValue();
        assertEquals(15, record.getPoints());
        assertEquals(PointsSourceType.CHECK_IN.getCode(), record.getSourceType());
        assertEquals(41L, record.getSourceId());
        assertEquals(115, record.getBalanceAfter());
    }

    @Test
    void revokeCheckInCreatesReversalAndRestoresEnrollment() {
        CheckInMapper checkInMapper = mock(CheckInMapper.class);
        EnrollmentMapper enrollmentMapper = mock(EnrollmentMapper.class);
        ActivityMapper activityMapper = mock(ActivityMapper.class);
        PointsRecordMapper pointsRecordMapper = mock(PointsRecordMapper.class);
        UserMapper userMapper = mock(UserMapper.class);
        DomainEventPublisher eventPublisher = mock(DomainEventPublisher.class);
        CheckInServiceImpl service = new CheckInServiceImpl(checkInMapper, enrollmentMapper,
                activityMapper, pointsRecordMapper, userMapper, eventPublisher);

        Enrollment enrollment = new Enrollment();
        enrollment.setId(21L);
        enrollment.setUserId(31L);
        enrollment.setEnrollmentStatus(2);
        enrollment.setPaymentStatus(1);
        when(enrollmentMapper.selectById(21L)).thenReturn(enrollment);
        CheckIn checkIn = new CheckIn();
        checkIn.setId(41L);
        checkIn.setEnrollmentId(21L);
        checkIn.setUserId(31L);
        checkIn.setStatus(1);
        when(checkInMapper.selectOne(any())).thenReturn(checkIn);
        PointsRecord granted = new PointsRecord();
        granted.setPoints(15);
        when(pointsRecordMapper.selectOne(any())).thenReturn(granted).thenReturn(null);
        when(userMapper.adjustPoints(31L, -15)).thenReturn(1);
        User user = new User();
        user.setAvailablePoints(100);
        when(userMapper.selectById(31L)).thenReturn(user);

        service.revokeCheckIn(21L);

        assertEquals(0, checkIn.getStatus());
        assertEquals(1, enrollment.getEnrollmentStatus());
        verify(userMapper).adjustPoints(31L, -15);
        ArgumentCaptor<PointsRecord> captor = ArgumentCaptor.forClass(PointsRecord.class);
        verify(pointsRecordMapper).insert(captor.capture());
        assertEquals(-15, captor.getValue().getPoints());
        assertEquals(PointsSourceType.CHECK_IN_REVERSAL.getCode(), captor.getValue().getSourceType());
        assertEquals(41L, captor.getValue().getSourceId());
        assertEquals(100, captor.getValue().getBalanceAfter());
    }
}
