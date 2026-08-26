package com.tcg.activity.controller;

import com.tcg.activity.service.EnrollmentService;
import com.tcg.activity.service.ActivityService;
import com.tcg.common.context.UserContext;
import com.tcg.common.entity.Activity;
import com.tcg.common.entity.Enrollment;
import com.tcg.common.entity.User;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.R;
import com.tcg.common.result.ResultCode;
import com.tcg.common.service.WechatPayService;
import com.tcg.user.mapper.UserMapper;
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
    private final ActivityService activityService;
    private final UserMapper userMapper;
    private final WechatPayService wechatPayService;

    @PostMapping("/create")
    public R<Map<String, Object>> create(@RequestBody EnrollmentRequest request) {
        if (request == null || request.getActivityId() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        Enrollment enrollment = enrollmentService.createEnrollment(
                request.getActivityId(), UserContext.getUserId());
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("enrollmentId", enrollment.getId());
        result.put("paymentStatus", enrollment.getPaymentStatus());
        if (Integer.valueOf(0).equals(enrollment.getPaymentStatus())) {
            if (wechatPayService.isEnabled()) {
                Long userId = UserContext.getUserId();
                User user = userMapper.selectById(userId);
                if (user == null || user.getOpenid() == null || user.getOpenid().isBlank()) {
                    throw new BusinessException(ResultCode.USER_NOT_EXIST, "用户微信身份缺失，无法支付");
                }
                Activity activity = activityService.getActivityDetail(request.getActivityId());
                Map<String, Object> payParams = wechatPayService.prepay(
                        user.getOpenid(),
                        enrollment.getOrderNo(),
                        "活动报名-" + activity.getTitle(),
                        enrollment.getPaymentAmountCents(),
                        "enrollment:" + enrollment.getOrderNo());
                result.put("payParams", payParams);
            } else {
                result.put("message", "微信支付未配置，报名将保持待支付状态");
            }
        }
        return R.ok(result);
    }

    @GetMapping("/status")
    public R<Map<String, Object>> status(@RequestParam Long activityId) {
        Enrollment enrollment = enrollmentService.getByUserAndActivity(
                UserContext.getUserId(), activityId);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("enrolled", enrollment != null);
        if (enrollment != null) {
            result.put("paymentStatus", enrollment.getPaymentStatus());
            result.put("enrollmentStatus", enrollment.getEnrollmentStatus());
        }
        return R.ok(result);
    }

    @PostMapping("/cancel")
    public R<Void> cancel(@RequestBody EnrollmentRequest request) {
        if (request == null || request.getActivityId() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        enrollmentService.cancelEnrollment(request.getActivityId(), UserContext.getUserId());
        return R.ok();
    }

    @PostMapping("/refund")
    public R<Void> refund(@RequestBody EnrollmentRequest request) {
        if (request == null || request.getActivityId() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        enrollmentService.refund(request.getActivityId(), UserContext.getUserId());
        return R.ok();
    }

    @Data
    public static class EnrollmentRequest {
        private Long activityId;
        private String realName;
        private String phone;
    }
}
