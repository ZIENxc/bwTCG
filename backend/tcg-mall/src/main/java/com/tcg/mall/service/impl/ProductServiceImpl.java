package com.tcg.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tcg.common.entity.Product;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.ResultCode;
import com.tcg.mall.mapper.ProductMapper;
import com.tcg.mall.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品服务实现类
 * 实现商品管理业务逻辑
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;

    /**
     * 分页查询商品列表
     *
     * @param current    当前页码
     * @param size       每页大小
     * @param categoryId 分类ID
     * @param keyword    搜索关键词
     * @return 商品分页数据
     */
    @Override
    public IPage<Product> pageProducts(Integer current, Integer size, Long categoryId, String keyword) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        // 只显示上架的商品（C端）
        wrapper.eq(Product::getStatus, 1);

        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Product::getName, keyword);
        }
        wrapper.orderByDesc(Product::getCreateTime);

        return productMapper.selectPage(Page.of(current, size), wrapper);
    }

    /**
     * 获取商品详情
     *
     * @param productId 商品ID
     * @return 商品详情
     */
    @Override
    public Product getProductDetail(Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_EXIST);
        }
        return product;
    }

    /**
     * 创建商品
     *
     * @param product 商品信息
     * @return 创建的商品
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Product createProduct(Product product) {
        if (product.getStatus() == null) {
            product.setStatus(1); // 默认上架
        }
        if (product.getTotalStock() == null) {
            product.setTotalStock(0);
        }
        if (product.getIsMultiSpec() == null) {
            product.setIsMultiSpec(0);
        }

        productMapper.insert(product);
        log.info("商品创建成功: productId={}", product.getId());
        return product;
    }

    /**
     * 更新商品
     *
     * @param productId 商品ID
     * @param product   商品信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProduct(Long productId, Product product) {
        Product existing = productMapper.selectById(productId);
        if (existing == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_EXIST);
        }

        product.setId(productId);
        productMapper.updateById(product);
        log.info("商品更新成功: productId={}", productId);
    }

    /**
     * 商品上架/下架
     *
     * @param productId 商品ID
     * @param status    状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProductStatus(Long productId, Integer status) {
        Product existing = productMapper.selectById(productId);
        if (existing == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_EXIST);
        }

        Product update = new Product();
        update.setId(productId);
        update.setStatus(status);
        productMapper.updateById(update);

        log.info("商品状态更新成功: productId={}, status={}", productId, status);
    }
}
