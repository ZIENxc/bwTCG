package com.tcg.activity.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tcg.activity.mapper.PointsRecordMapper;
import com.tcg.common.context.UserContext;
import com.tcg.common.entity.PointsRecord;
import com.tcg.common.result.R;
import com.tcg.common.vo.UserInfoVO;
import com.tcg.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** 小程序用户积分查询接口。 */
@RestController
@RequestMapping("/api/user/points")
@RequiredArgsConstructor
@Tag(name = "用户积分", description = "用户当前积分、积分明细查询")
public class UserPointsController {

    private final PointsRecordMapper pointsRecordMapper;
    private final UserService userService;

    @GetMapping("/summary")
    @Operation(summary = "查询积分汇总", description = "查询当前用户积分余额和即将过期积分")
    public R<Map<String, Object>> summary() {
        Long userId = UserContext.getUserId();
        UserInfoVO user = userService.getUserInfo(userId);
        LocalDateTime now = LocalDateTime.now();
        int expiringSoonPoints = pointsRecordMapper.sumExpiringPoints(userId, now.plusDays(30));
        Long expiringSoon = pointsRecordMapper.selectCount(new LambdaQueryWrapper<PointsRecord>()
                .eq(PointsRecord::getUserId, userId)
                .eq(PointsRecord::getExpired, 0)
                .gt(PointsRecord::getPoints, 0)
                .isNotNull(PointsRecord::getExpireTime)
                .gt(PointsRecord::getExpireTime, now)
                .lt(PointsRecord::getExpireTime, now.plusDays(30)));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("availablePoints", user.getAvailablePoints());
        result.put("totalPoints", user.getTotalPoints());
        result.put("expiringSoonCount", expiringSoon == null ? Long.valueOf(0) : expiringSoon);
        result.put("expiringSoonPoints", expiringSoonPoints);
        return R.ok(result);
    }

    @GetMapping("/records")
    @Operation(summary = "查询积分明细", description = "分页查询当前用户积分获取和消耗记录")
    public R<IPage<PointsRecord>> records(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long userId = UserContext.getUserId();
        return R.ok(pointsRecordMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<PointsRecord>()
                        .eq(PointsRecord::getUserId, userId)
                        .orderByDesc(PointsRecord::getCreateTime)));
    }
}
