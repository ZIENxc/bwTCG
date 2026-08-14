package com.tcg.activity.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tcg.activity.service.LotteryService;
import com.tcg.activity.vo.LotteryEligibilityVO;
import com.tcg.activity.vo.LotteryRecordVO;
import com.tcg.activity.vo.PrizeVO;
import com.tcg.activity.vo.WinnerVO;
import com.tcg.common.context.UserContext;
import com.tcg.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 抽奖控制器(C端)
 * 提供用户报名抽奖、查看奖品列表、查看中奖名单等接口
 * 支持「报名+统一开奖」模式
 *
 * @author TCG Team
 * @version 2.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/lottery")
@RequiredArgsConstructor
@Tag(name = "抽奖模块", description = "用户抽奖相关接口")
public class LotteryController {

    private final LotteryService lotteryService;

    /**
     * 查询用户抽奖达标状态
     *
     * @param activityId 活动ID
     * @return 达标状态（含场次进度、是否已报名等）
     */
    @GetMapping("/eligibility")
    @Operation(summary = "查询抽奖达标状态", description = "查询当前用户比赛场次进度和抽奖报名状态")
    public R<LotteryEligibilityVO> getEligibility(
            @Parameter(description = "活动ID")
            @RequestParam Long activityId) {
        Long userId = UserContext.getUserId();
        return R.ok(lotteryService.getEligibility(userId, activityId));
    }

    /**
     * 查询活动的奖品列表
     *
     * @param activityId 活动ID
     * @return 奖品列表
     */
    @GetMapping("/prizes")
    @Operation(summary = "查询活动奖品列表", description = "查询指定活动配置的所有奖品")
    public R<List<PrizeVO>> getPrizes(
            @Parameter(description = "活动ID")
            @RequestParam Long activityId) {
        return R.ok(lotteryService.getPrizesByActivity(activityId));
    }

    /**
     * 用户报名抽奖
     * 比赛场次达标后可报名，报名后等待商家统一开奖
     *
     * @param activityId 活动ID
     * @return 报名结果（含最新达标状态）
     */
    @PostMapping("/register")
    @Operation(summary = "用户报名抽奖", description = "比赛场次达标后可报名抽奖，报名后等待开奖")
    public R<LotteryEligibilityVO> register(
            @Parameter(description = "活动ID")
            @RequestParam Long activityId) {
        Long userId = UserContext.getUserId();
        log.info("用户报名抽奖: userId={}, activityId={}", userId, activityId);
        return R.ok(lotteryService.register(userId, activityId));
    }

    @PostMapping("/cancel")
    @Operation(summary = "用户取消抽选报名", description = "开奖前取消当前用户的抽选报名")
    public R<LotteryEligibilityVO> cancelRegistration(
            @Parameter(description = "活动ID") @RequestParam Long activityId) {
        Long userId = UserContext.getUserId();
        return R.ok(lotteryService.cancelRegistration(userId, activityId));
    }

    /**
     * 查询中奖名单
     *
     * @param activityId 活动ID
     * @return 中奖列表
     */
    @GetMapping("/winners")
    @Operation(summary = "查询中奖名单", description = "查询活动中奖用户列表")
    public R<List<WinnerVO>> getWinners(
            @Parameter(description = "活动ID")
            @RequestParam Long activityId) {
        return R.ok(lotteryService.getWinners(activityId));
    }

    /**
     * 查询我的抽奖记录
     *
     * @param activityId 活动ID(可选)
     * @param type       记录类型(可选，1-参与记录，2-中奖记录)
     * @param status     记录状态(可选)
     * @param page       页码
     * @param size       每页数量
     * @return 抽奖记录分页
     */
    @GetMapping("/records")
    @Operation(summary = "查询我的抽奖记录", description = "查询当前用户的抽奖历史记录")
    public R<IPage<LotteryRecordVO>> getMyRecords(
            @Parameter(description = "活动ID(可选)")
            @RequestParam(required = false) Long activityId,
            @Parameter(description = "记录类型(可选)：1-参与记录，2-中奖记录")
            @RequestParam(required = false) Integer type,
            @Parameter(description = "记录状态(可选)：0-待开奖，1-待领取，2-已领取，3-未中奖")
            @RequestParam(required = false) Integer status,
            @Parameter(description = "页码")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量")
            @RequestParam(defaultValue = "10") int size) {
        Long userId = UserContext.getUserId();
        return R.ok(lotteryService.getUserRecords(userId, activityId, type, status, page, size));
    }

    /**
     * 查询活动报名人数
     *
     * @param activityId 活动ID
     * @return 报名人数
     */
    @GetMapping("/registrations/count")
    @Operation(summary = "查询报名人数", description = "查询活动已报名抽奖的人数")
    public R<Integer> countRegistrations(
            @Parameter(description = "活动ID")
            @RequestParam Long activityId) {
        return R.ok(lotteryService.countRegistrations(activityId));
    }
}
