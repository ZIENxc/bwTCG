package com.tcg.activity.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tcg.activity.mapper.ActivityMapper;
import com.tcg.activity.mapper.MatchRecordMapper;
import com.tcg.common.context.UserContext;
import com.tcg.common.entity.Activity;
import com.tcg.common.entity.MatchRecord;
import com.tcg.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商家战绩管理控制器
 * 提供商家对活动战绩的查询、录入及可录入活动列表查询接口
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/merchant/match")
@RequiredArgsConstructor
@Tag(name = "商家战绩管理", description = "商家活动战绩录入与查询相关接口")
public class MatchController {

    private final MatchRecordMapper matchRecordMapper;
    private final ActivityMapper activityMapper;

    /**
     * 查询指定活动的战绩记录
     *
     * @param activityId 活动ID
     * @return 战绩记录列表
     */
    @GetMapping("/{activityId}")
    @Operation(summary = "查询活动战绩", description = "根据活动ID查询该活动的全部战绩记录")
    public R<List<MatchRecord>> listByActivity(
            @Parameter(description = "活动ID", required = true) @PathVariable Long activityId) {
        log.info("查询活动战绩: activityId={}", activityId);
        LambdaQueryWrapper<MatchRecord> wrapper = new LambdaQueryWrapper<MatchRecord>()
                .eq(MatchRecord::getActivityId, activityId)
                .orderByAsc(MatchRecord::getRank);
        List<MatchRecord> list = matchRecordMapper.selectList(wrapper);
        return R.ok(list);
    }

    /**
     * 录入/保存战绩记录
     *
     * @param matchRecord 战绩记录信息
     * @return 操作结果
     */
    @PostMapping("/")
    @Operation(summary = "录入战绩记录", description = "商家录入或保存活动战绩记录")
    public R<Void> saveMatchRecord(@RequestBody MatchRecord matchRecord) {
        log.info("录入战绩记录: activityId={}, userId={}",
                matchRecord.getActivityId(), matchRecord.getUserId());
        matchRecordMapper.insert(matchRecord);
        return R.ok();
    }

    /**
     * 查询可录入战绩的活动列表
     * 返回当前商家进行中(2)或已结束(3)的活动
     *
     * @return 活动列表
     */
    @GetMapping("/activities")
    @Operation(summary = "查询可录入战绩的活动", description = "查询当前商家进行中或已结束的活动列表，用于战绩录入选择")
    public R<List<Activity>> listMatchActivities() {
        Long merchantId = UserContext.getUserId();
        log.info("查询可录入战绩的活动: merchantId={}", merchantId);
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<Activity>()
                .eq(Activity::getMerchantId, merchantId)
                .ge(Activity::getStatus, 2)
                .orderByDesc(Activity::getStartTime);
        List<Activity> list = activityMapper.selectList(wrapper);
        return R.ok(list);
    }
}
