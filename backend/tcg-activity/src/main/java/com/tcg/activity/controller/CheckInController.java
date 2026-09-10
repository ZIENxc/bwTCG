package com.tcg.activity.controller;

import com.tcg.activity.service.ActivityService;
import com.tcg.activity.service.CheckInService;
import com.tcg.activity.service.CheckinActivityService;
import com.tcg.activity.service.EnrollmentService;
import com.tcg.activity.vo.CheckinActivityVO;
import com.tcg.common.context.UserContext;
import com.tcg.common.entity.Activity;
import com.tcg.common.entity.Enrollment;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.R;
import com.tcg.common.result.ResultCode;
import com.tcg.common.util.CheckinCodeUtil;
import com.tcg.common.util.QrCodeUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 用户端活动签到接口。 */
@RestController
@RequestMapping("/api/checkin")
@RequiredArgsConstructor
public class CheckInController {

    private final EnrollmentService enrollmentService;
    private final CheckInService checkInService;
    private final CheckinActivityService checkinActivityService;
    private final ActivityService activityService;
    private final CheckinCodeUtil checkinCodeUtil;
    private final QrCodeUtil qrCodeUtil;

    @GetMapping("/activities")
    public R<List<CheckinActivityVO>> activities() {
        return R.ok(checkinActivityService.listUserActivities(UserContext.getUserId()));
    }

    @GetMapping("/info")
    public R<Map<String, Object>> info(@RequestParam Long activityId) {
        Long userId = UserContext.getUserId();
        Enrollment enrollment = enrollmentService.getByUserAndActivity(userId, activityId);
        if (enrollment == null) {
            throw new BusinessException(ResultCode.ENROLLMENT_NOT_EXIST);
        }
        if (enrollment.getPaymentStatus() == null
                || enrollment.getPaymentStatus().intValue() != 1) {
            throw new BusinessException(ResultCode.PAYMENT_FAIL, "请先完成报名支付");
        }
        Activity activity = activityService.getActivityDetail(activityId);
        String checkinCode = checkinCodeUtil.generate(activityId, enrollment.getId(), userId);
        String qrContent = "TCG-CHECKIN:" + checkinCode;
        byte[] qrBytes = qrCodeUtil.generateQrCode(qrContent);
        String qrCodeUrl = "data:image/png;base64," + Base64.getEncoder().encodeToString(qrBytes);

        Map<String, Object> result = new HashMap<>();
        result.put("checkinCode", checkinCode);
        result.put("qrCodeUrl", qrCodeUrl);
        result.put("checkinStatus", checkInService.getByEnrollmentId(enrollment.getId()) == null ? 0 : 1);
        result.put("checkInPoints", activity == null ? 0 : activity.getCheckInPoints());
        return R.ok(result);
    }

    @PostMapping("/verify")
    public R<Void> verify(@RequestBody CheckInRequest request) {
        Long userId = UserContext.getUserId();
        if (request == null || request.getActivityId() == null || request.getLatitude() == null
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
