package com.tcg.activity.controller;

import com.tcg.activity.service.EnrollmentService;
import com.tcg.common.context.UserContext;
import com.tcg.common.entity.Enrollment;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.R;
import com.tcg.common.result.ResultCode;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** 用户端活动报名接口。 */
@RestController
@RequestMapping("/api/enrollment")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping("/create")
    public R<Map<String, Object>> create(@RequestBody EnrollmentRequest request) {
        if (request.getActivityId() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        Enrollment enrollment = enrollmentService.createEnrollment(
                request.getActivityId(), UserContext.getUserId());
        return R.ok(Map.of("enrollmentId", enrollment.getId()));
    }

    @GetMapping("/status")
    public R<Map<String, Boolean>> status(@RequestParam Long activityId) {
        Enrollment enrollment = enrollmentService.getByUserAndActivity(
                UserContext.getUserId(), activityId);
        return R.ok(Map.of("enrolled", enrollment != null));
    }

    @PostMapping("/cancel")
    public R<Void> cancel(@RequestBody EnrollmentRequest request) {
        if (request.getActivityId() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        enrollmentService.cancelEnrollment(request.getActivityId(), UserContext.getUserId());
        return R.ok();
    }

    @Data
    public static class EnrollmentRequest {
        private Long activityId;
        private String realName;
        private String phone;
    }
}
