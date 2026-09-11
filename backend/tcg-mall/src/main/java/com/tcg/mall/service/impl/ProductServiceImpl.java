package com.tcg.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tcg.common.entity.Product;
import com.tcg.common.entity.ProductSpec;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.ResultCode;
import com.tcg.mall.mapper.ProductMapper;
import com.tcg.mall.mapper.ProductSpecMapper;
import com.tcg.mall.service.ProductService;
import com.tcg.mall.vo.ProductDetailVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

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
    private final ProductSpecMapper productSpecMapper;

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
    public ProductDetailVO getProductDetail(Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null || !Integer.valueOf(1).equals(product.getStatus())) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_EXIST);
        }
        java.util.List<ProductSpec> productSpecs = productSpecMapper.selectList(
                new LambdaQueryWrapper<ProductSpec>()
                        .eq(ProductSpec::getProductId, productId)
                        .orderByAsc(ProductSpec::getId));
        ProductDetailVO vo = new ProductDetailVO();
        vo.setId(product.getId());
        vo.setName(product.getName());
        vo.setCoverImage(product.getCoverImage());
        vo.setCoverUrl(product.getCoverImage());
        vo.setImages(product.getImages());
        vo.setDescription(product.getDescription());
        vo.setBasePrice(product.getBasePrice());
        vo.setTotalStock(product.getTotalStock());
        vo.setPurchaseLimit(product.getPurchaseLimit() == null ? 0 : product.getPurchaseLimit());
        vo.setSupportExpress(product.getSupportExpress() == null ? 1 : product.getSupportExpress());
        vo.setSupportPickup(product.getSupportPickup() == null ? 1 : product.getSupportPickup());
        vo.setPointsPaymentMode(product.getPointsPaymentMode() == null ? 0 : product.getPointsPaymentMode());
        vo.setMaxPointsPerItem(product.getMaxPointsPerItem() == null ? 0 : product.getMaxPointsPerItem());
        if (productSpecs.isEmpty()) {
            vo.setSpecs(java.util.List.of());
            vo.setSkuList(java.util.List.of());
            return vo;
        }

        ProductDetailVO.SpecGroup group = new ProductDetailVO.SpecGroup();
        group.setId("sku");
        group.setName("规格");
        group.setOptions(productSpecs.stream().map(spec -> {
            ProductDetailVO.SpecOption option = new ProductDetailVO.SpecOption();
            option.setId(spec.getId());
            option.setName(spec.getSpecName());
            option.setValue(spec.getSpecName());
            return option;
        }).toList());
        vo.setSpecs(java.util.List.of(group));
        vo.setSkuList(productSpecs.stream().map(spec -> {
            ProductDetailVO.Sku sku = new ProductDetailVO.Sku();
            sku.setId(spec.getId());
            sku.setSpecOptionIds(java.util.List.of(String.valueOf(spec.getId())));
            sku.setPrice(spec.getPrice());
            sku.setStock(spec.getStock());
            return sku;
        }).toList());
        return vo;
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
        if (product == null || product.getName() == null || product.getName().trim().isEmpty()
                || product.getBasePrice() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "商品名称和价格不能为空");
        }
        if (product.getStatus() == null) {
            product.setStatus(1); // 默认上架
        }
        if (product.getTotalStock() == null) {
            product.setTotalStock(0);
        }
        List<ProductSpec> specs = product.getSpecs() == null ? List.of() : product.getSpecs();
        applySpecSummary(product, specs);
        if (product.getPurchaseLimit() == null) {
            product.setPurchaseLimit(0);
        }
        if (product.getSupportExpress() == null) {
            product.setSupportExpress(1);
        }
        if (product.getSupportPickup() == null) {
            product.setSupportPickup(1);
        }
        if (product.getPointsPaymentMode() == null) {
            product.setPointsPaymentMode(0);
        }
        if (product.getMaxPointsPerItem() == null) {
            product.setMaxPointsPerItem(0);
        }
        validateProductValues(product, true);
        product.setName(product.getName().trim());

        productMapper.insert(product);
        saveSpecs(product.getId(), specs);
        product.setSpecs(specs);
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
        if (product == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "商品信息不能为空");
        }
        Product existing = productMapper.selectById(productId);
        if (existing == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_EXIST);
        }

        List<ProductSpec> specs = product.getSpecs();
        if (specs != null) {
            applySpecSummary(product, specs);
        }
        validateProductValues(product, false);
        if (product.getName() != null) {
            product.setName(product.getName().trim());
        }
        product.setId(productId);
        productMapper.updateById(product);
        if (specs != null) {
            productSpecMapper.delete(new LambdaQueryWrapper<ProductSpec>()
                    .eq(ProductSpec::getProductId, productId));
            saveSpecs(productId, specs);
        }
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
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "商品状态不正确");
        }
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

    private void validateProductValues(Product product, boolean creating) {
        if (product.getName() != null && product.getName().trim().isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "商品名称不能为空");
        }
        if (product.getBasePrice() != null && product.getBasePrice().signum() < 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "商品价格不能小于0");
        }
        if (creating && product.getBasePrice() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "商品价格不能为空");
        }
        if (product.getTotalStock() != null && product.getTotalStock() < 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "商品库存不能小于0");
        }
        if (product.getPurchaseLimit() != null && product.getPurchaseLimit() < 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "限购数量不能小于0");
        }
        if (product.getStatus() != null && product.getStatus() != 0 && product.getStatus() != 1) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "商品状态不正确");
        }
        if (product.getIsMultiSpec() != null
                && product.getIsMultiSpec() != 0 && product.getIsMultiSpec() != 1) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "多规格标记不正确");
        }
        if (product.getSupportExpress() != null
                && product.getSupportExpress() != 0 && product.getSupportExpress() != 1) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "快递配送标记不正确");
        }
        if (product.getSupportPickup() != null
                && product.getSupportPickup() != 0 && product.getSupportPickup() != 1) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "到店自提标记不正确");
        }
        if (product.getPointsPaymentMode() != null
                && (product.getPointsPaymentMode() < 0 || product.getPointsPaymentMode() > 2)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "积分支付模式不正确");
        }
        if (product.getMaxPointsPerItem() != null && product.getMaxPointsPerItem() < 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "积分上限不能小于0");
        }
        if (product.getPointsPaymentMode() != null && product.getPointsPaymentMode() > 0
                && (product.getMaxPointsPerItem() == null || product.getMaxPointsPerItem() <= 0)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "支持积分的商品必须配置积分额度");
        }
    }

    private void applySpecSummary(Product product, List<ProductSpec> specs) {
        validateSpecs(specs);
        product.setIsMultiSpec(specs.isEmpty() ? 0 : 1);
        if (!specs.isEmpty()) {
            product.setTotalStock(specs.stream().mapToInt(ProductSpec::getStock).sum());
            BigDecimal lowestPrice = specs.stream()
                    .map(ProductSpec::getPrice)
                    .min(BigDecimal::compareTo)
                    .orElse(product.getBasePrice());
            product.setBasePrice(lowestPrice);
        }
    }

    private void validateSpecs(List<ProductSpec> specs) {
        for (ProductSpec spec : specs) {
            if (spec == null || spec.getSpecName() == null || spec.getSpecName().trim().isEmpty()) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "商品规格名称不能为空");
            }
            if (spec.getPrice() == null || spec.getPrice().signum() < 0) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "商品规格价格不正确");
            }
            if (spec.getStock() == null || spec.getStock() < 0) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "商品规格库存不正确");
            }
        }
    }

    private void saveSpecs(Long productId, List<ProductSpec> specs) {
        for (ProductSpec spec : specs) {
            spec.setId(null);
            spec.setProductId(productId);
            spec.setSpecName(spec.getSpecName().trim());
            if (spec.getSkuCode() != null) {
                spec.setSkuCode(spec.getSkuCode().trim());
            }
            spec.setDeleted(null);
            spec.setCreateTime(null);
            spec.setUpdateTime(null);
            productSpecMapper.insert(spec);
        }
    }
}
