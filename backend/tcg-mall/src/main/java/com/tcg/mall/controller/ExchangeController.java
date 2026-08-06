package com.tcg.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tcg.common.context.UserContext;
import com.tcg.common.entity.ExchangeProduct;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.R;
import com.tcg.common.result.ResultCode;
import com.tcg.mall.mapper.ExchangeProductMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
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
 * 商家兑换商品管理控制器
 * 提供积分兑换商品的增删改查及上下架管理接口
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/merchant/exchange")
@RequiredArgsConstructor
@Tag(name = "商家兑换商品管理", description = "积分兑换商品的增删改查及上下架管理")
public class ExchangeController {

    private final ExchangeProductMapper exchangeProductMapper;

    /**
     * 查询兑换商品列表
     * 返回当前商家名下的所有兑换商品
     *
     * @return 兑换商品列表
     */
    @GetMapping("/list")
    @Operation(summary = "查询兑换商品列表", description = "查询当前商家的所有积分兑换商品")
    public R<List<ExchangeProduct>> list() {
        Long merchantId = UserContext.getUserId();
        log.info("查询兑换商品列表: merchantId={}", merchantId);
        List<ExchangeProduct> list = exchangeProductMapper.selectList(
                new LambdaQueryWrapper<ExchangeProduct>()
                        .eq(ExchangeProduct::getMerchantId, merchantId)
                        .orderByDesc(ExchangeProduct::getCreateTime));
        return R.ok(list);
    }

    /**
     * 创建兑换商品
     *
     * @param exchangeProduct 兑换商品信息
     * @return 创建后的兑换商品
     */
    @PostMapping("/")
    @Operation(summary = "创建兑换商品", description = "商家创建新的积分兑换商品")
    public R<ExchangeProduct> create(@RequestBody ExchangeProduct exchangeProduct) {
        Long merchantId = UserContext.getUserId();
        log.info("创建兑换商品: merchantId={}, name={}", merchantId, exchangeProduct.getName());
        exchangeProduct.setMerchantId(merchantId);
        exchangeProductMapper.insert(exchangeProduct);
        return R.ok(exchangeProduct);
    }

    /**
     * 更新兑换商品
     *
     * @param id              兑换商品ID
     * @param exchangeProduct 兑换商品信息
     * @return 操作结果
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新兑换商品", description = "商家更新指定兑换商品的信息")
    public R<Void> update(
            @Parameter(description = "兑换商品ID") @PathVariable Long id,
            @RequestBody ExchangeProduct exchangeProduct) {
        log.info("更新兑换商品: id={}", id);
        ExchangeProduct existing = exchangeProductMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.EXCHANGE_PRODUCT_NOT_EXIST);
        }
        exchangeProduct.setId(id);
        exchangeProductMapper.updateById(exchangeProduct);
        return R.ok();
    }

    /**
     * 切换兑换商品上下架状态
     *
     * @param id   兑换商品ID
     * @param body 请求体，包含 status 字段（0-下架，1-上架）
     * @return 操作结果
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "切换兑换商品状态", description = "商家切换兑换商品的上下架状态")
    public R<Void> toggleStatus(
            @Parameter(description = "兑换商品ID") @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        log.info("切换兑换商品状态: id={}", id);
        ExchangeProduct existing = exchangeProductMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.EXCHANGE_PRODUCT_NOT_EXIST);
        }
        Object statusObj = body.get("status");
        if (statusObj == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        ExchangeProduct update = new ExchangeProduct();
        update.setId(id);
        update.setStatus(Integer.valueOf(statusObj.toString()));
        exchangeProductMapper.updateById(update);
        return R.ok();
    }

    /**
     * 删除兑换商品
     * 逻辑删除，不会从数据库中物理移除
     *
     * @param id 兑换商品ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除兑换商品", description = "商家删除指定的积分兑换商品")
    public R<Void> delete(@Parameter(description = "兑换商品ID") @PathVariable Long id) {
        log.info("删除兑换商品: id={}", id);
        exchangeProductMapper.deleteById(id);
        return R.ok();
    }
}
