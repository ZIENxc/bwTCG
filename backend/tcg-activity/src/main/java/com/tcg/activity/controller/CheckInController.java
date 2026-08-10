package com.tcg.activity.controller;

import com.tcg.activity.service.CheckInService;
import com.tcg.activity.service.EnrollmentService;
import com.tcg.common.context.UserContext;
import com.tcg.common.entity.Enrollment;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.R;
import com.tcg.common.result.ResultCode;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 用户端活动签到接口。 */
@RestController
@RequestMapping("/api/checkin")
@RequiredArgsConstructor
public class CheckInController {

    private final EnrollmentService enrollmentService;
    private final CheckInService checkInService;

    @PostMapping("/verify")
    public R<Void> verify(@RequestBody CheckInRequest request) {
        Long userId = UserContext.getUserId();
        if (request.getActivityId() == null || request.getLatitude() == null
                || request.getLongitude() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        Enrollment enrollment = enrollmentService.getByUserAndActivity(userId, request.getActivityId());
        if (enrollment == null) {
            throw new BusinessException(ResultCode.ENROLLMENT_NOT_EXIST);
        }
        checkInService.scanCheckIn(enrollment.getId(), userId,
                request.getLatitude(), request.getLongitude());
        return R.ok();
    }

    @Data
    public static class CheckInRequest {
        private Long activityId;
        private Double latitude;
        private Double longitude;
    }
}
