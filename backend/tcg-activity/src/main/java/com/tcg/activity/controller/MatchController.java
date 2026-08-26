package com.tcg.activity.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tcg.activity.mapper.ActivityMapper;
import com.tcg.activity.mapper.MatchRecordMapper;
import com.tcg.common.constant.CommonConstants;
import com.tcg.common.context.UserContext;
import com.tcg.common.entity.Activity;
import com.tcg.common.entity.MatchRecord;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.R;
import com.tcg.common.result.ResultCode;
import com.tcg.common.util.QrCodeUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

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
    private final RedisTemplate<String, Object> redisTemplate;
    private final QrCodeUtil qrCodeUtil;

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
    @PostMapping("")
    @Operation(summary = "录入战绩记录", description = "商家录入或保存活动战绩记录")
    public R<Void> saveMatchRecord(@RequestBody MatchRecord matchRecord) {
        if (matchRecord == null || matchRecord.getActivityId() == null
                || matchRecord.getUserId() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "活动和用户不能为空");
        }
        Activity activity = activityMapper.selectById(matchRecord.getActivityId());
        if (activity == null || !Integer.valueOf(1).equals(activity.getType())) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_EXIST, "只能为赛事活动录入战绩");
        }
        log.info("录入战绩记录: activityId={}, userId={}",
                matchRecord.getActivityId(), matchRecord.getUserId());
        MatchRecord record = new MatchRecord();
        record.setActivityId(matchRecord.getActivityId());
        record.setUserId(matchRecord.getUserId());
        record.setRank(nonNegativeOrZero(matchRecord.getRank()));
        record.setWinCount(nonNegativeOrZero(matchRecord.getWinCount()));
        record.setLoseCount(nonNegativeOrZero(matchRecord.getLoseCount()));
        record.setPointsEarned(nonNegativeOrZero(matchRecord.getPointsEarned()));
        record.setRemark(matchRecord.getRemark());
        matchRecordMapper.insert(record);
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

    /**
     * 生成商家实时参赛动态码。
     *
     * @param activityId 活动ID
     * @return 动态码、二维码图片及有效期
     */
    @GetMapping("/dynamic-code")
    @Operation(summary = "生成参赛动态码", description = "生成短时有效的参赛扫码二维码")
    public R<Map<String, Object>> createDynamicCode(
            @Parameter(description = "活动ID", required = true)
            @RequestParam Long activityId) {
        Long merchantId = UserContext.getUserId();
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null || !merchantId.equals(activity.getMerchantId())) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_EXIST);
        }
        if (!Integer.valueOf(1).equals(activity.getType())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "只能为赛事活动生成参赛动态码");
        }
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        if (activity.getStartTime() != null && now.isBefore(activity.getStartTime()
                .minusHours(CommonConstants.CHECKIN_BEFORE_HOURS))) {
            throw new BusinessException(ResultCode.CHECKIN_TIME_INVALID, "尚未进入参赛记录时间窗口");
        }
        if (activity.getEndTime() != null && now.isAfter(activity.getEndTime())) {
            throw new BusinessException(ResultCode.CHECKIN_TIME_INVALID, "赛事已结束");
        }
        String code = "M" + UUID.randomUUID().toString().replace("-", "")
                .substring(0, 8).toUpperCase(Locale.ROOT);
        String key = CommonConstants.REDIS_KEY_MATCH_DYNAMIC_CODE + code;
        redisTemplate.opsForValue().set(key, activityId + ":" + merchantId,
                CommonConstants.MATCH_DYNAMIC_CODE_TTL_SECONDS, TimeUnit.SECONDS);

        String qrContent = "TCG-MATCH:" + code;
        byte[] qrBytes = qrCodeUtil.generateQrCode(qrContent);
        String qrCodeUrl = "data:image/png;base64," + Base64.getEncoder().encodeToString(qrBytes);
        Map<String, Object> result = new java.util.LinkedHashMap<>();
        result.put("code", code);
        result.put("qrContent", qrContent);
        result.put("qrCodeUrl", qrCodeUrl);
        result.put("expiresAt", System.currentTimeMillis()
                + CommonConstants.MATCH_DYNAMIC_CODE_TTL_SECONDS * 1000);
        return R.ok(result);
    }

    private int nonNegativeOrZero(Integer value) {
        return value == null ? 0 : Math.max(value, 0);
    }
}
