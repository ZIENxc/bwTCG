package com.tcg.activity.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tcg.activity.mapper.PointsRuleMapper;
import com.tcg.common.context.UserContext;
import com.tcg.common.entity.PointsRule;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.R;
import com.tcg.common.result.ResultCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 商家积分规则管理控制器
 * 提供商家对自有积分规则的查询、创建、更新及启用/禁用操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/merchant/points")
@RequiredArgsConstructor
@Tag(name = "商家积分规则管理", description = "商家积分规则CRUD及启用/禁用相关接口")
public class MerchantPointsController {

    private final PointsRuleMapper pointsRuleMapper;

    /**
     * 查询当前商家积分规则列表
     *
     * @return 积分规则列表
     */
    @GetMapping("/rules")
    @Operation(summary = "查询积分规则列表", description = "查询当前商家的全部积分规则")
    public R<List<PointsRule>> listRules() {
        Long merchantId = UserContext.getUserId();
        log.info("查询商家积分规则列表: merchantId={}", merchantId);
        LambdaQueryWrapper<PointsRule> wrapper = new LambdaQueryWrapper<PointsRule>()
                .eq(PointsRule::getMerchantId, merchantId)
                .orderByDesc(PointsRule::getCreateTime);
        List<PointsRule> list = pointsRuleMapper.selectList(wrapper);
        return R.ok(list);
    }

    /**
     * 创建积分规则
     * 商家ID取自当前登录上下文
     *
     * @param pointsRule 积分规则信息
     * @return 创建的积分规则
     */
    @PostMapping("/rules")
    @Operation(summary = "创建积分规则", description = "商家创建新的积分规则")
    public R<PointsRule> createRule(@RequestBody PointsRule pointsRule) {
        Long merchantId = UserContext.getUserId();
        pointsRule.setMerchantId(merchantId);
        log.info("创建积分规则: merchantId={}", merchantId);
        pointsRuleMapper.insert(pointsRule);
        return R.ok(pointsRule);
    }

    /**
     * 更新积分规则
     *
     * @param id         规则ID
     * @param pointsRule 积分规则信息
     * @return 操作结果
     */
    @PutMapping("/rules/{id}")
    @Operation(summary = "更新积分规则", description = "商家更新积分规则信息")
    public R<Void> updateRule(
            @Parameter(description = "规则ID") @PathVariable Long id,
            @RequestBody PointsRule pointsRule) {
        log.info("更新积分规则: id={}", id);
        pointsRule.setId(id);
        pointsRuleMapper.updateById(pointsRule);
        return R.ok();
    }

    /**
     * 切换积分规则状态（启用/禁用）
     *
     * @param id   规则ID
     * @param body 请求体，需包含 status（0-禁用，1-启用）
     * @return 操作结果
     */
    @PutMapping("/rules/{id}/toggle")
    @Operation(summary = "切换积分规则状态", description = "商家启用或禁用积分规则")
    public R<Void> toggleRule(
            @Parameter(description = "规则ID") @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        Integer status = toInteger(body.get("status"));
        log.info("切换积分规则状态: id={}, status={}", id, status);
        PointsRule pointsRule = pointsRuleMapper.selectById(id);
        if (pointsRule == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        pointsRule.setStatus(status);
        pointsRuleMapper.updateById(pointsRule);
        return R.ok();
    }

    /**
     * 将请求体中的对象转换为Integer
     *
     * @param value 对象值
     * @return Integer值
     */
    private Integer toInteger(Object value) {
        if (value == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        return Integer.valueOf(value.toString());
    }
}
