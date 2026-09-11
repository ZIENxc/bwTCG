package com.tcg.mall.service.impl;

import com.tcg.common.entity.Product;
import com.tcg.common.entity.ProductSpec;
import com.tcg.mall.mapper.ProductMapper;
import com.tcg.mall.mapper.ProductSpecMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductServiceImplTest {

    private ProductMapper productMapper;
    private ProductSpecMapper productSpecMapper;
    private ProductServiceImpl service;

    @BeforeEach
    void setUp() {
        productMapper = mock(ProductMapper.class);
        productSpecMapper = mock(ProductSpecMapper.class);
        service = new ProductServiceImpl(productMapper, productSpecMapper);
    }

    @Test
    void shouldPersistSpecsAndUseSpecSummaryWhenCreatingProduct() {
        Product product = new Product();
        product.setName("测试商品");
        product.setBasePrice(new BigDecimal("3000"));
        product.setTotalStock(999);
        product.setSpecs(List.of(
                spec("标准版", "2000", 3),
                spec("豪华版", "5000", 2)));
        when(productMapper.insert(any(Product.class))).thenAnswer(invocation -> {
            invocation.<Product>getArgument(0).setId(10L);
            return 1;
        });

        Product result = service.createProduct(product);

        assertEquals(1, result.getIsMultiSpec());
        assertEquals(5, result.getTotalStock());
        assertEquals(new BigDecimal("2000"), result.getBasePrice());
        ArgumentCaptor<ProductSpec> captor = ArgumentCaptor.forClass(ProductSpec.class);
        verify(productSpecMapper, org.mockito.Mockito.times(2)).insert(captor.capture());
        assertEquals(List.of(10L, 10L), captor.getAllValues().stream()
                .map(ProductSpec::getProductId).toList());
    }

    private ProductSpec spec(String name, String price, int stock) {
        ProductSpec spec = new ProductSpec();
        spec.setSpecName(name);
        spec.setPrice(new BigDecimal(price));
        spec.setStock(stock);
        return spec;
    }
}
