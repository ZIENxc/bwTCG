package com.tcg.activity.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tcg.activity.service.ActivityService;
import com.tcg.common.entity.Activity;
import com.tcg.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 活动控制器
 * 提供活动CRUD和查询相关接口
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/activity")
@RequiredArgsConstructor
@Tag(name = "活动管理", description = "活动CRUD和查询相关接口")
public class ActivityController {

    private final ActivityService activityService;

    /**
     * 分页查询活动列表
     *
     * @param current   当前页码
     * @param size      每页大小
     * @param status    活动状态
     * @param format    赛制
     * @param type      活动类型
     * @param activeOnly 是否仅查询未结束、未开奖的活动
     * @param timeRange 时间范围
     * @return 活动分页数据
     */
    @GetMapping("/list")
    @Operation(summary = "查询活动列表", description = "支持按时间、赛制、状态筛选活动")
    public R<IPage<Activity>> listActivities(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "活动状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "赛制") @RequestParam(required = false) Integer format,
            @Parameter(description = "活动类型：1-赛事活动，2-抽选活动") @RequestParam(required = false) Integer type,
            @Parameter(description = "是否仅查询未结束、未开奖的活动")
            @RequestParam(defaultValue = "false") Boolean activeOnly,
            @Parameter(description = "时间范围：week/month/all") @RequestParam(defaultValue = "all") String timeRange) {
        log.info("查询活动列表: current={}, size={}, status={}, format={}, type={}, activeOnly={}, timeRange={}",
                current, size, status, format, type, activeOnly, timeRange);
        IPage<Activity> page = activityService.pageActivities(
                current, size, status, format, type, activeOnly, timeRange);
        return R.ok(page);
    }

    /**
     * 获取活动详情
     *
     * @param activityId 活动ID
     * @return 活动详情
     */
    @GetMapping("/detail/{activityId}")
    @Operation(summary = "获取活动详情", description = "获取指定活动的详细信息")
    public R<Activity> getActivityDetail(
            @Parameter(description = "活动ID") @PathVariable Long activityId) {
        log.info("获取活动详情: activityId={}", activityId);
        Activity activity = activityService.getActivityDetail(activityId);
        return R.ok(activity);
    }

    /**
     * 获取积分排行榜
     *
     * @param periodType 周期类型
     * @return 排行榜数据
     */
    @GetMapping("/ranking")
    @Operation(summary = "获取积分排行榜", description = "获取周榜/月榜/总榜数据")
    public R<List<Map<String, Object>>> getPointsRanking(
            @Parameter(description = "周期类型：week/month/year") @RequestParam(defaultValue = "all") String periodType) {
        log.info("获取积分排行榜: periodType={}", periodType);
        List<Map<String, Object>> ranking = activityService.getPointsRanking(null, periodType);
        return R.ok(ranking);
    }
}
