package com.tcg.activity.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tcg.activity.mapper.ActivityMapper;
import com.tcg.activity.mapper.CheckInMapper;
import com.tcg.activity.mapper.EnrollmentMapper;
import com.tcg.activity.service.CheckInService;
import com.tcg.activity.vo.EnrollmentVO;
import com.tcg.common.entity.Activity;
import com.tcg.common.entity.CheckIn;
import com.tcg.common.entity.Enrollment;
import com.tcg.common.entity.User;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.R;
import com.tcg.common.result.ResultCode;
import com.tcg.common.util.CheckinCodeUtil;
import com.tcg.user.mapper.UserMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 商家签到核销控制器
 * 提供商家对活动报名人员的扫码核销、手动核销、撤销、名单及统计接口。
 *
 * @author TCG Team
 * @version 1.1.0
 */
@Slf4j
@RestController
@RequestMapping("/api/merchant/checkin")
@RequiredArgsConstructor
@Tag(name = "商家签到核销", description = "商家签到核销管理相关接口")
public class MerchantCheckinController {

    private final EnrollmentMapper enrollmentMapper;
    private final CheckInService checkInService;
    private final CheckInMapper checkInMapper;
    private final ActivityMapper activityMapper;
    private final UserMapper userMapper;
    private final CheckinCodeUtil checkinCodeUtil;

    /**
     * 查询活动的报名列表用于签到核销。
     *
     * @param activityId 活动ID
     * @param page       页码
     * @param size       每页大小
     * @param status     状态（0-已取消，1-已报名，2-已签到）
     * @return 报名分页
     */
    @GetMapping("/enrollments")
    @Operation(summary = "查询签到报名列表", description = "根据活动ID分页查询报名列表，支持按签到状态筛选")
    public R<Page<EnrollmentVO>> listEnrollments(
            @Parameter(description = "活动ID", required = true) @RequestParam Long activityId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "状态（0-已取消，1-已报名，2-已签到）")
            @RequestParam(required = false) Integer status) {
        log.info("查询签到报名列表: activityId={}, page={}, size={}, status={}",
                activityId, page, size, status);
        LambdaQueryWrapper<Enrollment> wrapper = new LambdaQueryWrapper<Enrollment>()
                .eq(Enrollment::getActivityId, activityId)
                .eq(status != null, Enrollment::getEnrollmentStatus, status)
                .orderByDesc(Enrollment::getCreateTime);
        Page<Enrollment> source = enrollmentMapper.selectPage(new Page<>(page, size), wrapper);
        return R.ok(toEnrollmentPage(source));
    }

    /**
     * 核销签到，支持按报名ID或核销码。
     *
     * @param body 请求体
     * @return 核销结果
     */
    @PostMapping("/verify")
    @Operation(summary = "核销签到", description = "根据核销码或报名ID完成签到核销")
    public R<Map<String, Object>> verify(@RequestBody Map<String, Object> body) {
        if (body == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        Enrollment enrollment;
        if (body.get("enrollmentId") != null) {
            enrollment = enrollmentMapper.selectById(toLong(body.get("enrollmentId")));
            if (enrollment == null) {
                throw new BusinessException(ResultCode.ENROLLMENT_NOT_EXIST);
            }
        } else {
            Long activityId = toLong(body.get("activityId"));
            String checkCode = body.get("checkCode") == null ? null : body.get("checkCode").toString();
            if (activityId == null || checkCode == null || checkCode.isBlank()) {
                throw new BusinessException(ResultCode.PARAM_ERROR);
            }
            enrollment = resolveByCheckCode(activityId, checkCode);
        }
        log.info("扫码核销签到: enrollmentId={}", enrollment.getId());
        checkInService.merchantCheckIn(enrollment.getId());
        return R.ok(successResult(enrollment));
    }

    /**
     * 获取报名详情。
     *
     * @param enrollmentId 报名ID
     * @return 报名详情
     */
    @GetMapping("/{enrollmentId}")
    @Operation(summary = "获取报名详情", description = "根据报名ID获取报名详细信息")
    public R<Enrollment> getEnrollment(
            @Parameter(description = "报名ID") @PathVariable Long enrollmentId) {
        Enrollment enrollment = enrollmentMapper.selectById(enrollmentId);
        if (enrollment == null) {
            throw new BusinessException(ResultCode.ENROLLMENT_NOT_EXIST);
        }
        return R.ok(enrollment);
    }

    /**
     * 手动核销签到。
     *
     * @param enrollmentId 报名ID
     * @return 核销结果
     */
    @PutMapping("/{enrollmentId}")
    @Operation(summary = "手动核销签到", description = "根据报名ID手动完成签到核销")
    public R<Map<String, Object>> manualCheckin(
            @Parameter(description = "报名ID") @PathVariable Long enrollmentId) {
        Enrollment enrollment = enrollmentMapper.selectById(enrollmentId);
        if (enrollment == null) {
            throw new BusinessException(ResultCode.ENROLLMENT_NOT_EXIST);
        }
        checkInService.merchantCheckIn(enrollmentId);
        return R.ok(successResult(enrollment));
    }

    /**
     * 撤销签到。
     *
     * @param enrollmentId 报名ID
     * @return 操作结果
     */
    @PutMapping("/{enrollmentId}/revoke")
    @Operation(summary = "撤销签到", description = "撤销指定报名的签到记录，恢复报名状态为已报名")
    public R<Void> revoke(@Parameter(description = "报名ID") @PathVariable Long enrollmentId) {
        log.info("撤销签到: enrollmentId={}", enrollmentId);
        checkInService.revokeCheckIn(enrollmentId);
        return R.ok();
    }

    /**
     * 查询活动签到统计。
     *
     * @param activityId 活动ID
     * @return 报名人数、已签到人数、未签到人数和签到率
     */
    @GetMapping("/stats")
    @Operation(summary = "查询签到统计", description = "统计活动报名人数、已签到人数和签到率")
    public R<Map<String, Object>> stats(
            @Parameter(description = "活动ID", required = true) @RequestParam Long activityId) {
        Long total = enrollmentMapper.selectCount(new LambdaQueryWrapper<Enrollment>()
                .eq(Enrollment::getActivityId, activityId)
                .ne(Enrollment::getEnrollmentStatus, 0));
        Long checked = enrollmentMapper.selectCount(new LambdaQueryWrapper<Enrollment>()
                .eq(Enrollment::getActivityId, activityId)
                .eq(Enrollment::getEnrollmentStatus, 2));
        long totalValue = total == null ? 0 : total;
        long checkedValue = checked == null ? 0 : checked;
        BigDecimal rate = totalValue == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(checkedValue * 100.0 / totalValue).setScale(1, RoundingMode.HALF_UP);
        Map<String, Object> result = new java.util.LinkedHashMap<>();
        result.put("total", totalValue);
        result.put("checked", checkedValue);
        result.put("unchecked", totalValue - checkedValue);
        result.put("checkinRate", rate);
        return R.ok(result);
    }

    private Enrollment resolveByCheckCode(Long activityId, String checkCode) {
        String rawCode = checkCode.startsWith("TCG-CHECKIN:")
                ? checkCode.substring("TCG-CHECKIN:".length()) : checkCode;
        Long[] parsed = checkinCodeUtil.parse(rawCode);
        Enrollment enrollment = enrollmentMapper.selectById(parsed[1]);
        if (enrollment == null || !activityId.equals(enrollment.getActivityId())
                || !parsed[0].equals(activityId) || !parsed[2].equals(enrollment.getUserId())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "核销码无效或不属于该活动");
        }
        return enrollment;
    }

    private Page<EnrollmentVO> toEnrollmentPage(Page<Enrollment> source) {
        List<Enrollment> records = source.getRecords();
        Set<Long> userIds = records.stream().map(Enrollment::getUserId).collect(Collectors.toSet());
        Map<Long, User> users = userIds.isEmpty() ? Map.of()
                : userMapper.selectBatchIds(userIds).stream()
                        .collect(Collectors.toMap(User::getId, Function.identity()));
        Activity activity = records.isEmpty() ? null
                : activityMapper.selectById(records.get(0).getActivityId());
        String activityTitle = activity == null ? "" : activity.getTitle();

        Page<EnrollmentVO> target = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        target.setRecords(records.stream().map(enrollment -> {
            EnrollmentVO vo = new EnrollmentVO();
            vo.setId(enrollment.getId());
            vo.setActivityId(enrollment.getActivityId());
            vo.setActivityTitle(activityTitle);
            vo.setUserId(enrollment.getUserId());
            User user = users.get(enrollment.getUserId());
            vo.setNickname(user == null ? null : user.getNickname());
            vo.setPhone(user == null ? null : user.getPhone());
            vo.setCheckCode(checkinCodeUtil.generate(enrollment.getActivityId(),
                    enrollment.getId(), enrollment.getUserId()));
            vo.setEnrollmentStatus(enrollment.getEnrollmentStatus());
            vo.setPaymentStatus(enrollment.getPaymentStatus());
            vo.setEnrolledAt(toMillis(enrollment.getCreateTime()));
            CheckIn checkIn = checkInMapper.selectOne(new LambdaQueryWrapper<CheckIn>()
                    .eq(CheckIn::getEnrollmentId, enrollment.getId())
                    .eq(CheckIn::getStatus, 1)
                    .last("LIMIT 1"));
            vo.setCheckedInAt(toMillis(checkIn == null ? null : checkIn.getCreateTime()));
            return vo;
        }).toList());
        return target;
    }

    private Map<String, Object> successResult(Enrollment enrollment) {
        Page<EnrollmentVO> page = toEnrollmentPage(
                new Page<Enrollment>(1, 1).setRecords(List.of(enrollment)));
        Map<String, Object> result = new java.util.LinkedHashMap<>();
        result.put("success", true);
        result.put("enrollment", page.getRecords().isEmpty() ? null : page.getRecords().get(0));
        result.put("message", "核销成功");
        return result;
    }

    private Long toMillis(LocalDateTime value) {
        return value == null ? null : value.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    private Long toLong(Object value) {
        if (value == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        try {
            return Long.valueOf(value.toString());
        } catch (NumberFormatException e) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "ID格式不正确");
        }
    }
}
