package com.tcg.mall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tcg.common.context.UserContext;
import com.tcg.common.entity.Product;
import com.tcg.common.result.R;
import com.tcg.mall.service.ProductService;
import com.tcg.mall.vo.ProductDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 商品控制器
 * 提供商品CRUD和查询相关接口
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
@Tag(name = "商品管理", description = "商品CRUD和查询相关接口")
public class ProductController {

    private final ProductService productService;

    /**
     * 分页查询商品列表
     *
     * @param current    当前页码
     * @param size       每页大小
     * @param categoryId 分类ID
     * @param keyword    搜索关键词
     * @return 商品分页数据
     */
    @GetMapping("/list")
    @Operation(summary = "查询商品列表", description = "支持分类筛选和关键词搜索")
    public R<IPage<Product>> listProducts(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword) {
        log.info("查询商品列表: current={}, size={}, categoryId={}, keyword={}",
                current, size, categoryId, keyword);
        IPage<Product> page = productService.pageProducts(current, size, categoryId, keyword);
        return R.ok(page);
    }

    /**
     * 获取商品详情
     *
     * @param productId 商品ID
     * @return 商品详情
     */
    @GetMapping("/detail/{productId}")
    @Operation(summary = "获取商品详情", description = "获取指定商品的详细信息")
    public R<ProductDetailVO> getProductDetail(
            @Parameter(description = "商品ID") @PathVariable Long productId) {
        log.info("获取商品详情: productId={}", productId);
        ProductDetailVO product = productService.getProductDetail(productId);
        return R.ok(product);
    }

    /**
     * 创建商品（商家）
     *
     * @param product 商品信息
     * @return 创建的商品
     */
    @PostMapping("/publish")
    @Operation(summary = "发布商品", description = "商家发布新商品")
    public R<Product> publishProduct(@RequestBody Product product) {
        Long merchantId = UserContext.getUserId();
        product.setMerchantId(merchantId);
        log.info("发布商品: merchantId={}", merchantId);
        Product created = productService.createProduct(product);
        return R.ok(created);
    }

    /**
     * 更新商品（商家）
     *
     * @param productId 商品ID
     * @param product   商品信息
     * @return 操作结果
     */
    @PutMapping("/update/{productId}")
    @Operation(summary = "更新商品", description = "商家更新商品信息")
    public R<Void> updateProduct(
            @Parameter(description = "商品ID") @PathVariable Long productId,
            @RequestBody Product product) {
        log.info("更新商品: productId={}", productId);
        productService.updateProduct(productId, product);
        return R.ok();
    }

    /**
     * 商品上架/下架（商家）
     *
     * @param productId 商品ID
     * @param status    状态
     * @return 操作结果
     */
    @PutMapping("/{productId}/status")
    @Operation(summary = "更新商品状态", description = "商家上架或下架商品")
    public R<Void> updateProductStatus(
            @Parameter(description = "商品ID") @PathVariable Long productId,
            @Parameter(description = "状态：0-下架，1-上架") @RequestParam Integer status) {
        log.info("更新商品状态: productId={}, status={}", productId, status);
        productService.updateProductStatus(productId, status);
        return R.ok();
    }
}
