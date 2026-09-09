package com.tcg.activity.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tcg.activity.dto.ActivityDTO;
import com.tcg.activity.service.ActivityService;
import com.tcg.activity.vo.ActivityVO;
import com.tcg.common.context.UserContext;
import com.tcg.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 商家活动管理入口，业务规则统一由 ActivityService 处理。 */
@Slf4j
@RestController
@RequestMapping("/api/merchant/activity")
@RequiredArgsConstructor
@Tag(name = "商家活动管理", description = "商家活动CRUD及取消相关接口")
public class MerchantActivityController {

    private final ActivityService activityService;

    @GetMapping("/list")
    @Operation(summary = "查询商家活动列表")
    public R<Page<ActivityVO>> listActivities(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        Long merchantId = UserContext.getUserId();
        return R.ok(activityService.pageMerchantActivities(
                merchantId, page, size, status, keyword));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取活动详情")
    public R<ActivityVO> getActivity(@Parameter(description = "活动ID") @PathVariable Long id) {
        return R.ok(activityService.getMerchantActivity(UserContext.getUserId(), id));
    }

    @PostMapping
    @Operation(summary = "创建活动")
    public R<ActivityVO> createActivity(@Valid @RequestBody ActivityDTO request) {
        Long merchantId = UserContext.getUserId();
        log.info("创建活动: merchantId={}", merchantId);
        return R.ok(activityService.createMerchantActivity(merchantId, request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新活动")
    public R<Void> updateActivity(@PathVariable Long id,
                                  @Valid @RequestBody ActivityDTO request) {
        activityService.updateMerchantActivity(UserContext.getUserId(), id, request);
        return R.ok();
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "取消活动")
    public R<Void> cancelActivity(@PathVariable Long id) {
        activityService.cancelMerchantActivity(UserContext.getUserId(), id);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除活动")
    public R<Void> deleteActivity(@PathVariable Long id) {
        activityService.deleteMerchantActivity(UserContext.getUserId(), id);
        return R.ok();
    }

    @PutMapping("/{id}/restore")
    @Operation(summary = "恢复已删除活动")
    public R<Void> restoreActivity(@PathVariable Long id) {
        activityService.restoreMerchantActivity(UserContext.getUserId(), id);
        return R.ok();
    }
}
