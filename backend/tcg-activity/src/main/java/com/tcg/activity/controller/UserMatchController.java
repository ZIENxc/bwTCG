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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/** 小程序用户扫码记录参赛次数接口。 */
@Slf4j
@RestController
@RequestMapping("/api/match")
@RequiredArgsConstructor
public class UserMatchController {

    private final MatchRecordMapper matchRecordMapper;
    private final ActivityMapper activityMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @PostMapping("/record-by-code")
    public R<Map<String, Object>> recordByCode(@RequestBody Map<String, Object> body) {
        String rawCode = body.get("code") == null ? null : body.get("code").toString();
        if (rawCode == null || rawCode.isBlank()) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        String code = rawCode.startsWith("TCG-MATCH:")
                ? rawCode.substring("TCG-MATCH:".length()) : rawCode;
        Object value = redisTemplate.opsForValue().get(
                CommonConstants.REDIS_KEY_MATCH_DYNAMIC_CODE + code);
        if (value == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "动态码不存在或已过期");
        }
        String[] parts = value.toString().split(":", 2);
        if (parts.length != 2) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "动态码无效");
        }
        Long activityId = Long.valueOf(parts[0]);
        Long merchantId = Long.valueOf(parts[1]);
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null || !merchantId.equals(activity.getMerchantId())) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_EXIST);
        }

        Long userId = UserContext.getUserId();
        MatchRecord existing = matchRecordMapper.selectOne(new LambdaQueryWrapper<MatchRecord>()
                .eq(MatchRecord::getActivityId, activityId)
                .eq(MatchRecord::getUserId, userId)
                .eq(MatchRecord::getRemark, "官方小程序扫码参赛")
                .last("LIMIT 1"));
        if (existing == null) {
            MatchRecord record = new MatchRecord();
            record.setActivityId(activityId);
            record.setUserId(userId);
            record.setRank(0);
            record.setWinCount(0);
            record.setLoseCount(0);
            record.setPointsEarned(0);
            record.setRemark("官方小程序扫码参赛");
            matchRecordMapper.insert(record);
            log.info("扫码记录参赛次数: userId={}, activityId={}", userId, activityId);
        }

        int matchCount = matchRecordMapper.countUserLotteryQualifyingCount(userId);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("recorded", true);
        result.put("activityId", activityId);
        result.put("activityTitle", activity.getTitle());
        result.put("matchCount", matchCount);
        return R.ok(result);
    }
}
