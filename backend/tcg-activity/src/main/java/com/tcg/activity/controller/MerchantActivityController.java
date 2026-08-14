package com.tcg.activity.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tcg.activity.mapper.ActivityMapper;
import com.tcg.activity.mapper.LotteryRecordMapper;
import com.tcg.activity.dto.ActivityDTO;
import com.tcg.activity.vo.ActivityVO;
import com.tcg.common.context.UserContext;
import com.tcg.common.entity.Activity;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.R;
import com.tcg.common.result.ResultCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.Instant;
import java.time.ZoneId;

/**
 * 商家活动管理控制器
 * 提供商家对自有活动的增删改查及取消操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/merchant/activity")
@RequiredArgsConstructor
@Tag(name = "商家活动管理", description = "商家活动CRUD及取消相关接口")
public class MerchantActivityController {

    private final ActivityMapper activityMapper;
    private final LotteryRecordMapper lotteryRecordMapper;

    /**
     * 分页查询当前商家活动列表
     * 支持按活动状态和标题关键词筛选
     *
     * @param page    当前页码
     * @param size    每页大小
     * @param status  活动状态
     * @param keyword 标题关键词（模糊匹配）
     * @return 活动分页数据
     */
    @GetMapping("/list")
    @Operation(summary = "查询商家活动列表", description = "分页查询当前商家的活动，支持状态和关键词筛选")
    public R<Page<ActivityVO>> listActivities(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "活动状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "标题关键词") @RequestParam(required = false) String keyword) {
        Long merchantId = UserContext.getUserId();
        log.info("查询商家活动列表: merchantId={}, page={}, size={}, status={}, keyword={}",
                merchantId, page, size, status, keyword);

        Page<Activity> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<Activity>()
                .eq(Activity::getMerchantId, merchantId)
                .eq(status != null, Activity::getStatus, status)
                .like(keyword != null && !keyword.trim().isEmpty(), Activity::getTitle, keyword)
                .orderByDesc(Activity::getStartTime);
        Page<Activity> source = activityMapper.selectPage(pageObj, wrapper);
        Page<ActivityVO> result = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        result.setRecords(source.getRecords().stream().map(this::toActivityVO).toList());
        return R.ok(result);
    }

    /**
     * 获取活动详情
     *
     * @param id 活动ID
     * @return 活动详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取活动详情", description = "根据活动ID获取活动详细信息")
    public R<ActivityVO> getActivity(@Parameter(description = "活动ID") @PathVariable Long id) {
        log.info("获取活动详情: id={}", id);
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_EXIST);
        }
        return R.ok(toActivityVO(activity));
    }

    /**
     * 创建活动
     * 商家ID取自当前登录上下文，初始报名人数为0，状态置为报名中(1)
     *
     * @param activity 活动信息
     * @return 创建的活动
     */
    @PostMapping("")
    @Operation(summary = "创建活动", description = "商家创建新活动")
    public R<ActivityVO> createActivity(@RequestBody ActivityDTO request) {
        Long merchantId = UserContext.getUserId();
        validateCheckInPoints(request);
        Activity activity = toActivity(request);
        activity.setMerchantId(merchantId);
        activity.setCurrentParticipants(0);
        activity.setStatus(1);
        activity.setLatitude(0D);
        activity.setLongitude(0D);
        if (activity.getAddress() == null) {
            activity.setAddress("");
        }
        if (activity.getFormat() == null) {
            activity.setFormat(1);
        }
        // start_time/end_time 为数据库NOT NULL字段，若未设置则填充默认值
        if (activity.getStartTime() == null) {
            activity.setStartTime(LocalDateTime.now());
        }
        if (activity.getEndTime() == null) {
            // 抽奖活动用开奖时间作为结束时间，否则默认7天后
            activity.setEndTime(activity.getDrawTime() != null
                    ? activity.getDrawTime()
                    : LocalDateTime.now().plusDays(7));
        }
        log.info("创建活动: merchantId={}", merchantId);
        activityMapper.insert(activity);
        return R.ok(ActivityVO.from(activity));
    }

    /**
     * 更新活动
     *
     * @param id       活动ID
     * @param activity 活动信息
     * @return 操作结果
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新活动", description = "商家更新活动信息")
    public R<Void> updateActivity(
            @Parameter(description = "活动ID") @PathVariable Long id,
            @RequestBody ActivityDTO request) {
        log.info("更新活动: id={}", id);
        validateCheckInPoints(request);
        Activity activity = toActivity(request);
        activity.setId(id);
        activityMapper.updateById(activity);
        return R.ok();
    }

    private Activity toActivity(ActivityDTO request) {
        Activity activity = new Activity();
        activity.setType(request.getType());
        activity.setTitle(request.getTitle());
        activity.setDescription(request.getDescription());
        activity.setCoverImage(request.getCoverImage());
        activity.setAddress(request.getLocation());
        activity.setEnrollStartTime(toDateTime(request.getEnrollStartTime()));
        activity.setEnrollEndTime(toDateTime(request.getEnrollEndTime()));
        activity.setStartTime(toDateTime(request.getActivityStartTime()));
        activity.setEndTime(toDateTime(request.getActivityEndTime()));
        activity.setDrawTime(toDateTime(request.getDrawTime()));
        activity.setMaxParticipants(request.getMaxParticipants());
        activity.setFee(request.getFee());
        activity.setCheckInPoints(Integer.valueOf(1).equals(request.getType())
                ? defaultZero(request.getCheckInPoints()) : 0);
        activity.setRequiredMatchCount(request.getRequiredMatchCount());
        return activity;
    }

    private void validateCheckInPoints(ActivityDTO request) {
        Integer points = request.getCheckInPoints();
        if (Integer.valueOf(1).equals(request.getType())
                && points != null && (points < 0 || points > 100000)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "签到积分必须在0到100000之间");
        }
    }

    private int defaultZero(Integer value) {
        return value == null ? 0 : value;
    }

    private LocalDateTime toDateTime(Long timestamp) {
        return timestamp == null ? null
                : LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault());
    }

    private ActivityVO toActivityVO(Activity activity) {
        ActivityVO vo = ActivityVO.from(activity);
        if (Integer.valueOf(2).equals(activity.getType())) {
            vo.setCurrentParticipants(lotteryRecordMapper.countEffectiveRegistrations(activity.getId()));
        }
        return vo;
    }

    /**
     * 取消活动
     * 将活动状态置为已取消(0)
     *
     * @param id 活动ID
     * @return 操作结果
     */
    @PutMapping("/{id}/cancel")
    @Operation(summary = "取消活动", description = "商家取消活动，将状态置为已取消")
    public R<Void> cancelActivity(@Parameter(description = "活动ID") @PathVariable Long id) {
        log.info("取消活动: id={}", id);
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_EXIST);
        }
        activity.setStatus(0);
        activityMapper.updateById(activity);
        return R.ok();
    }

    /**
     * 删除活动（逻辑删除）
     * 进行中的活动不允许删除
     *
     * @param id 活动ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除活动", description = "商家删除活动，逻辑删除，进行中的活动不可删除")
    public R<Void> deleteActivity(@Parameter(description = "活动ID") @PathVariable Long id) {
        log.info("删除活动: id={}", id);
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_EXIST);
        }
        // 进行中的活动不允许删除
        if (activity.getStatus() != null && activity.getStatus() == 2) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "进行中的活动不允许删除");
        }
        activityMapper.deleteById(id);
        return R.ok();
    }
}
