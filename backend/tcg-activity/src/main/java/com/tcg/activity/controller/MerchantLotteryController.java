package com.tcg.activity.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tcg.activity.dto.PrizeDTO;
import com.tcg.activity.service.LotteryService;
import com.tcg.activity.vo.LotteryRecordVO;
import com.tcg.activity.vo.PrizeVO;
import com.tcg.activity.vo.WinnerVO;
import com.tcg.common.context.UserContext;
import com.tcg.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 抽奖管理控制器(商家端)
 * 提供奖品管理、活动奖品配置、开奖、抽奖记录等接口
 * 支持「报名+统一开奖」模式
 *
 * @author TCG Team
 * @version 2.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/merchant/lottery")
@RequiredArgsConstructor
@Tag(name = "抽奖管理(商家端)", description = "商家奖品管理相关接口")
public class MerchantLotteryController {

    private final LotteryService lotteryService;

    /**
     * 查询奖品列表
     *
     * @param page  页码
     * @param size  每页数量
     * @param name  奖品名称(模糊查询)
     * @param level 奖品等级
     * @param status 状态
     * @return 奖品分页
     */
    @GetMapping("/prizes")
    @Operation(summary = "查询奖品列表", description = "查询商家的所有奖品")
    public R<IPage<PrizeVO>> getPrizeList(
            @Parameter(description = "页码")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "奖品名称")
            @RequestParam(required = false) String name,
            @Parameter(description = "奖品等级")
            @RequestParam(required = false) Integer level,
            @Parameter(description = "状态")
            @RequestParam(required = false) Integer status) {
        Long merchantId = UserContext.getUserId();
        return R.ok(lotteryService.getPrizeList(merchantId, page, size, name, level, status));
    }

    /**
     * 查询奖品详情
     *
     * @param id 奖品ID
     * @return 奖品详情
     */
    @GetMapping("/prizes/{id}")
    @Operation(summary = "查询奖品详情", description = "查询单个奖品详情")
    public R<PrizeVO> getPrize(
            @Parameter(description = "奖品ID")
            @PathVariable Long id) {
        Long merchantId = UserContext.getUserId();
        return R.ok(lotteryService.getPrizeById(merchantId, id));
    }

    /**
     * 创建奖品
     *
     * @param prizeDTO 奖品信息
     * @return 创建的奖品
     */
    @PostMapping("/prizes")
    @Operation(summary = "创建奖品", description = "创建一个新的奖品")
    public R<PrizeVO> createPrize(@Valid @RequestBody PrizeDTO prizeDTO) {
        Long merchantId = UserContext.getUserId();
        log.info("创建奖品: merchantId={}, prizeName={}", merchantId, prizeDTO.getName());
        return R.ok(lotteryService.createPrize(merchantId, prizeDTO));
    }

    /**
     * 更新奖品
     *
     * @param id       奖品ID
     * @param prizeDTO 奖品信息
     * @return 更新的奖品
     */
    @PutMapping("/prizes/{id}")
    @Operation(summary = "更新奖品", description = "更新奖品信息")
    public R<PrizeVO> updatePrize(
            @Parameter(description = "奖品ID")
            @PathVariable Long id,
            @RequestBody PrizeDTO prizeDTO) {
        Long merchantId = UserContext.getUserId();
        prizeDTO.setId(id);
        log.info("更新奖品: merchantId={}, prizeId={}", merchantId, id);
        return R.ok(lotteryService.updatePrize(merchantId, prizeDTO));
    }

    /**
     * 删除奖品
     *
     * @param id 奖品ID
     * @return 操作结果
     */
    @DeleteMapping("/prizes/{id}")
    @Operation(summary = "删除奖品", description = "删除指定奖品")
    public R<Void> deletePrize(
            @Parameter(description = "奖品ID")
            @PathVariable Long id) {
        Long merchantId = UserContext.getUserId();
        log.info("删除奖品: merchantId={}, prizeId={}", merchantId, id);
        lotteryService.deletePrize(merchantId, id);
        return R.ok();
    }

    /**
     * 查询活动已配置的奖品ID列表
     *
     * @param activityId 活动ID
     * @return 奖品ID列表
     */
    @GetMapping("/activity-prizes/{activityId}")
    @Operation(summary = "查询活动奖品配置", description = "查询活动已配置的奖品ID列表")
    public R<List<Long>> getConfiguredPrizes(
            @Parameter(description = "活动ID")
            @PathVariable Long activityId) {
        Long merchantId = UserContext.getUserId();
        return R.ok(lotteryService.getConfiguredPrizeIds(merchantId, activityId));
    }

    /**
     * 配置活动奖品
     *
     * @param activityId 活动ID
     * @param prizeIds   奖品ID列表
     * @return 操作结果
     */
    @PostMapping("/activity-prizes/{activityId}")
    @Operation(summary = "配置活动奖品", description = "为活动配置可抽取的奖品")
    public R<Void> configActivityPrizes(
            @Parameter(description = "活动ID")
            @PathVariable Long activityId,
            @RequestBody List<Long> prizeIds) {
        Long merchantId = UserContext.getUserId();
        log.info("配置活动奖品: merchantId={}, activityId={}, prizeCount={}",
                merchantId, activityId, prizeIds == null ? 0 : prizeIds.size());
        lotteryService.configActivityPrizes(merchantId, activityId, prizeIds);
        return R.ok();
    }

    /**
     * 执行开奖
     * 从所有报名用户中抽取中奖者
     *
     * @param activityId 活动ID
     * @return 中奖记录列表
     */
    @PostMapping("/draw/{activityId}")
    @Operation(summary = "执行开奖", description = "从报名用户中统一抽取中奖者")
    public R<List<WinnerVO>> openLottery(
            @Parameter(description = "活动ID")
            @PathVariable Long activityId) {
        Long merchantId = UserContext.getUserId();
        log.info("商家发起开奖: merchantId={}, activityId={}", merchantId, activityId);
        return R.ok(lotteryService.openLottery(merchantId, activityId));
    }

    /**
     * 查询中奖名单
     *
     * @param activityId 活动ID
     * @return 中奖列表
     */
    @GetMapping("/winners/{activityId}")
    @Operation(summary = "查询中奖名单", description = "查询活动中奖用户列表")
    public R<List<WinnerVO>> getWinners(
            @Parameter(description = "活动ID")
            @PathVariable Long activityId) {
        return R.ok(lotteryService.getWinners(activityId));
    }

    /**
     * 查询抽奖记录列表
     *
     * @param activityId 活动ID(可为空)
     * @param page       页码
     * @param size       每页数量
     * @return 抽奖记录分页
     */
    @GetMapping("/records")
    @Operation(summary = "查询抽奖记录", description = "查询商家的抽奖记录列表")
    public R<IPage<LotteryRecordVO>> getRecordList(
            @Parameter(description = "活动ID")
            @RequestParam(required = false) Long activityId,
            @Parameter(description = "页码")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量")
            @RequestParam(defaultValue = "10") int size) {
        Long merchantId = UserContext.getUserId();
        return R.ok(lotteryService.getRecordList(merchantId, activityId, page, size));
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

    /**
     * 核销奖品
     *
     * @param recordId 抽奖记录ID
     * @param remark   核销备注
     * @return 操作结果
     */
    @PostMapping("/claim/{recordId}")
    @Operation(summary = "核销奖品", description = "核销用户中奖的奖品")
    public R<Void> claimPrize(
            @Parameter(description = "抽奖记录ID")
            @PathVariable Long recordId,
            @Parameter(description = "核销备注")
            @RequestParam(required = false) String remark) {
        Long merchantId = UserContext.getUserId();
        log.info("核销奖品: merchantId={}, recordId={}, remark={}", merchantId, recordId, remark);
        lotteryService.claimPrize(merchantId, recordId, remark);
        return R.ok();
    }
}
