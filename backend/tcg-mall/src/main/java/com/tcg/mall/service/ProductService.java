package com.tcg.mall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tcg.common.entity.Product;
import com.tcg.mall.vo.ProductDetailVO;

/**
 * 商品服务接口
 * 提供商品管理相关业务逻辑
 *
 * @author TCG Team
 * @version 1.0.0
 */
public interface ProductService {

    /**
     * 分页查询商品列表
     *
     * @param current    当前页码
     * @param size       每页大小
     * @param categoryId 分类ID
     * @param keyword    搜索关键词
     * @return 商品分页数据
     */
    IPage<Product> pageProducts(Integer current, Integer size, Long categoryId, String keyword);

    /**
     * 获取商品详情
     *
     * @param productId 商品ID
     * @return 商品详情
     */
    ProductDetailVO getProductDetail(Long productId);

    /**
     * 创建商品（商家）
     *
     * @param product 商品信息
     * @return 创建的商品
     */
    Product createProduct(Product product);

    /**
     * 更新商品（商家）
     *
     * @param productId 商品ID
     * @param product   商品信息
     */
    void updateProduct(Long productId, Product product);

    /**
     * 商品上架/下架
     *
     * @param productId 商品ID
     * @param status    状态（0-下架，1-上架）
     */
    void updateProductStatus(Long productId, Integer status);
}
