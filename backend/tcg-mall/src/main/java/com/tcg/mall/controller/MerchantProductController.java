package com.tcg.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tcg.common.context.UserContext;
import com.tcg.common.entity.Product;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.R;
import com.tcg.common.result.ResultCode;
import com.tcg.mall.mapper.ProductMapper;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 商家商品管理控制器
 * 提供商家对自有商品的增删改查及上下架操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/merchant/product")
@RequiredArgsConstructor
@Tag(name = "商家商品管理", description = "商家商品CRUD及上下架相关接口")
public class MerchantProductController {

    private final ProductMapper productMapper;

    /**
     * 分页查询当前商家商品列表
     * 支持按商品状态和名称关键词筛选
     *
     * @param page    当前页码
     * @param size    每页大小
     * @param status  商品状态（0-下架，1-上架）
     * @param keyword 商品名称关键词（模糊匹配）
     * @return 商品分页数据
     */
    @GetMapping("/list")
    @Operation(summary = "查询商家商品列表", description = "分页查询当前商家的商品，支持状态和名称关键词筛选")
    public R<Page<Product>> listProducts(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "商品状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "商品名称关键词") @RequestParam(required = false) String keyword) {
        Long merchantId = UserContext.getUserId();
        log.info("查询商家商品列表: merchantId={}, page={}, size={}, status={}, keyword={}",
                merchantId, page, size, status, keyword);

        Page<Product> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getMerchantId, merchantId)
                .eq(status != null, Product::getStatus, status)
                .like(keyword != null && !keyword.trim().isEmpty(), Product::getName, keyword)
                .orderByDesc(Product::getCreateTime);
        Page<Product> result = productMapper.selectPage(pageObj, wrapper);
        return R.ok(result);
    }

    /**
     * 获取商品详情
     *
     * @param id 商品ID
     * @return 商品详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取商品详情", description = "根据商品ID获取商品详细信息")
    public R<Product> getProduct(@Parameter(description = "商品ID") @PathVariable Long id) {
        log.info("获取商品详情: id={}", id);
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_EXIST);
        }
        return R.ok(product);
    }

    /**
     * 创建商品
     * 商家ID取自当前登录上下文
     *
     * @param product 商品信息
     * @return 创建的商品
     */
    @PostMapping("")
    @Operation(summary = "创建商品", description = "商家创建新商品")
    public R<Product> createProduct(@RequestBody Product product) {
        Long merchantId = UserContext.getUserId();
        product.setMerchantId(merchantId);
        // 设置默认值，避免数据库NOT NULL约束报错
        if (product.getStatus() == null) {
            product.setStatus(1);
        }
        if (product.getIsMultiSpec() == null) {
            product.setIsMultiSpec(0);
        }
        if (product.getBasePrice() == null) {
            product.setBasePrice(java.math.BigDecimal.ZERO);
        }
        if (product.getTotalStock() == null) {
            product.setTotalStock(0);
        }
        if (product.getPurchaseLimit() == null) {
            product.setPurchaseLimit(0);
        }
        if (product.getSupportExpress() == null) {
            product.setSupportExpress(1);
        }
        if (product.getSupportPickup() == null) {
            product.setSupportPickup(1);
        }
        log.info("创建商品: merchantId={}", merchantId);
        productMapper.insert(product);
        return R.ok(product);
    }

    /**
     * 更新商品
     *
     * @param id      商品ID
     * @param product 商品信息
     * @return 操作结果
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新商品", description = "商家更新商品信息")
    public R<Void> updateProduct(
            @Parameter(description = "商品ID") @PathVariable Long id,
            @RequestBody Product product) {
        log.info("更新商品: id={}", id);
        product.setId(id);
        productMapper.updateById(product);
        return R.ok();
    }

    /**
     * 更新商品状态（上架/下架）
     *
     * @param id   商品ID
     * @param body 请求体，需包含 status（0-下架，1-上架）
     * @return 操作结果
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "更新商品状态", description = "商家上架或下架商品")
    public R<Void> updateProductStatus(
            @Parameter(description = "商品ID") @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        Integer status = toInteger(body.get("status"));
        log.info("更新商品状态: id={}, status={}", id, status);
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_EXIST);
        }
        product.setStatus(status);
        productMapper.updateById(product);
        return R.ok();
    }

    /**
     * 删除商品
     * 通过MyBatis-Plus逻辑删除
     *
     * @param id 商品ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除商品", description = "商家删除商品（逻辑删除）")
    public R<Void> deleteProduct(@Parameter(description = "商品ID") @PathVariable Long id) {
        log.info("删除商品: id={}", id);
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_EXIST);
        }
        productMapper.deleteById(id);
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
