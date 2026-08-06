package com.tcg.activity.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tcg.activity.mapper.CheckInMapper;
import com.tcg.activity.mapper.EnrollmentMapper;
import com.tcg.common.entity.CheckIn;
import com.tcg.common.entity.Enrollment;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.R;
import com.tcg.common.result.ResultCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 商家签到核销控制器
 * 提供商家对活动报名人员的签到核销、撤销及相关查询接口
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/merchant/checkin")
@RequiredArgsConstructor
@Tag(name = "商家签到核销", description = "商家签到核销管理相关接口")
public class MerchantCheckinController {

    private final EnrollmentMapper enrollmentMapper;
    private final CheckInMapper checkInMapper;

    /**
     * 查询活动的报名列表用于签到核销
     * 支持按报名状态（签到状态）筛选
     *
     * @param activityId 活动ID
     * @param status     报名状态（1-已报名，2-已签到）
     * @return 报名列表
     */
    @GetMapping("/enrollments")
    @Operation(summary = "查询签到报名列表", description = "根据活动ID查询报名列表，支持按签到状态筛选")
    public R<List<Enrollment>> listEnrollments(
            @Parameter(description = "活动ID", required = true) @RequestParam Long activityId,
            @Parameter(description = "报名状态") @RequestParam(required = false) Integer status) {
        log.info("查询签到报名列表: activityId={}, status={}", activityId, status);
        LambdaQueryWrapper<Enrollment> wrapper = new LambdaQueryWrapper<Enrollment>()
                .eq(Enrollment::getActivityId, activityId)
                .eq(status != null, Enrollment::getEnrollmentStatus, status)
                .orderByDesc(Enrollment::getCreateTime);
        List<Enrollment> list = enrollmentMapper.selectList(wrapper);
        return R.ok(list);
    }

    /**
     * 手动核销签到
     * 根据报名ID创建手动签到记录，并将报名状态更新为已签到(2)
     *
     * @param body 请求体，需包含 enrollmentId
     * @return 操作结果
     */
    @PostMapping("/verify")
    @Operation(summary = "手动核销签到", description = "商家根据报名ID手动完成签到核销")
    @Transactional(rollbackFor = Exception.class)
    public R<Void> verify(@RequestBody Map<String, Object> body) {
        Long enrollmentId = toLong(body.get("enrollmentId"));
        log.info("手动核销签到: enrollmentId={}", enrollmentId);

        Enrollment enrollment = enrollmentMapper.selectById(enrollmentId);
        if (enrollment == null) {
            throw new BusinessException(ResultCode.ENROLLMENT_NOT_EXIST);
        }

        CheckIn existing = checkInMapper.selectOne(
                new LambdaQueryWrapper<CheckIn>().eq(CheckIn::getEnrollmentId, enrollmentId));
        if (existing != null) {
            throw new BusinessException(ResultCode.CHECKIN_ALREADY_DONE);
        }

        CheckIn checkIn = new CheckIn();
        checkIn.setEnrollmentId(enrollmentId);
        checkIn.setUserId(enrollment.getUserId());
        checkIn.setActivityId(enrollment.getActivityId());
        checkIn.setCheckinType(2); // 手动核销
        checkIn.setStatus(1); // 签到成功
        checkInMapper.insert(checkIn);

        enrollment.setEnrollmentStatus(2); // 已签到
        enrollmentMapper.updateById(enrollment);
        return R.ok();
    }

    /**
     * 获取报名详情
     *
     * @param enrollmentId 报名ID
     * @return 报名详情
     */
    @GetMapping("/{enrollmentId}")
    @Operation(summary = "获取报名详情", description = "根据报名ID获取报名详细信息")
    public R<Enrollment> getEnrollment(
            @Parameter(description = "报名ID") @PathVariable Long enrollmentId) {
        log.info("获取报名详情: enrollmentId={}", enrollmentId);
        Enrollment enrollment = enrollmentMapper.selectById(enrollmentId);
        if (enrollment == null) {
            throw new BusinessException(ResultCode.ENROLLMENT_NOT_EXIST);
        }
        return R.ok(enrollment);
    }

    /**
     * 撤销签到
     * 删除该报名对应的签到记录，并将报名状态恢复为已报名(1)
     *
     * @param enrollmentId 报名ID
     * @return 操作结果
     */
    @PutMapping("/{enrollmentId}/revoke")
    @Operation(summary = "撤销签到", description = "撤销指定报名的签到记录，恢复报名状态为已报名")
    @Transactional(rollbackFor = Exception.class)
    public R<Void> revoke(@Parameter(description = "报名ID") @PathVariable Long enrollmentId) {
        log.info("撤销签到: enrollmentId={}", enrollmentId);

        Enrollment enrollment = enrollmentMapper.selectById(enrollmentId);
        if (enrollment == null) {
            throw new BusinessException(ResultCode.ENROLLMENT_NOT_EXIST);
        }

        checkInMapper.delete(new LambdaQueryWrapper<CheckIn>()
                .eq(CheckIn::getEnrollmentId, enrollmentId));

        enrollment.setEnrollmentStatus(1); // 已报名
        enrollmentMapper.updateById(enrollment);
        return R.ok();
    }

    /**
     * 将请求体中的对象转换为Long
     *
     * @param value 对象值
     * @return Long值
     */
    private Long toLong(Object value) {
        if (value == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        return Long.valueOf(value.toString());
    }
}
