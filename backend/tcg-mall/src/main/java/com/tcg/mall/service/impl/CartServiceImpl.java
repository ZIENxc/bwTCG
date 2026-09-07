package com.tcg.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tcg.common.entity.CartItem;
import com.tcg.common.entity.Product;
import com.tcg.common.entity.ProductSpec;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.ResultCode;
import com.tcg.mall.dto.CartItemDTO;
import com.tcg.mall.mapper.CartItemMapper;
import com.tcg.mall.mapper.ProductMapper;
import com.tcg.mall.mapper.ProductSpecMapper;
import com.tcg.mall.service.CartService;
import com.tcg.mall.vo.CartItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/** 购物车业务实现。 */
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartItemMapper cartItemMapper;
    private final ProductMapper productMapper;
    private final ProductSpecMapper productSpecMapper;

    @Override
    public List<CartItemVO> list(Long userId) {
        List<CartItem> items = cartItemMapper.selectList(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .orderByDesc(CartItem::getCreateTime));
        List<CartItemVO> result = new ArrayList<>();
        for (CartItem item : items) {
            Product product = productMapper.selectById(item.getProductId());
            if (product == null) {
                continue;
            }
            ProductSpec spec = item.getSpecId() == null ? null : productSpecMapper.selectById(item.getSpecId());
            CartItemVO vo = new CartItemVO();
            vo.setId(item.getId());
            vo.setProductId(item.getProductId());
            vo.setSpecId(item.getSpecId());
            vo.setQuantity(item.getQuantity());
            vo.setName(product.getName());
            vo.setCoverUrl(product.getCoverImage());
            vo.setPrice(spec == null ? product.getBasePrice() : spec.getPrice());
            vo.setSpecText(spec == null ? null : spec.getSpecName());
            vo.setStock(spec == null ? product.getTotalStock() : spec.getStock());
            vo.setPurchaseLimit(product.getPurchaseLimit() == null ? 0 : product.getPurchaseLimit());
            vo.setSupportExpress(product.getSupportExpress() == null ? 1 : product.getSupportExpress());
            vo.setSupportPickup(product.getSupportPickup() == null ? 1 : product.getSupportPickup());
            vo.setPointsPaymentMode(product.getPointsPaymentMode() == null ? 0 : product.getPointsPaymentMode());
            vo.setMaxPointsPerItem(product.getMaxPointsPerItem() == null ? 0 : product.getMaxPointsPerItem());
            result.add(vo);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(Long userId, CartItemDTO request) {
        int quantity = requireQuantity(request.getQuantity());
        Product product = requireProduct(request.getProductId());
        ProductSpec spec = requireSpec(product, request.getSpecId());
        int stock = spec == null ? product.getTotalStock() : spec.getStock();

        CartItem existing = cartItemMapper.selectOne(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getProductId, product.getId())
                .eq(request.getSpecId() != null, CartItem::getSpecId, request.getSpecId())
                .isNull(request.getSpecId() == null, CartItem::getSpecId));
        int targetQuantity = quantity + (existing == null ? 0 : existing.getQuantity());
        if (targetQuantity > stock) {
            throw new BusinessException(ResultCode.PRODUCT_STOCK_INSUFFICIENT);
        }
        if (existing == null) {
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setProductId(product.getId());
            item.setSpecId(request.getSpecId());
            item.setQuantity(quantity);
            item.setSelected(1);
            cartItemMapper.insert(item);
        } else {
            existing.setQuantity(targetQuantity);
            cartItemMapper.updateById(existing);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long userId, CartItemDTO request) {
        int quantity = requireQuantity(request.getQuantity());
        CartItem item = requireOwnedItem(userId, request.getId());
        Product product = requireProduct(item.getProductId());
        ProductSpec spec = requireSpec(product, item.getSpecId());
        int stock = spec == null ? product.getTotalStock() : spec.getStock();
        if (quantity > stock) {
            throw new BusinessException(ResultCode.PRODUCT_STOCK_INSUFFICIENT);
        }
        item.setQuantity(quantity);
        cartItemMapper.updateById(item);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId, Long cartId) {
        cartItemMapper.deleteById(requireOwnedItem(userId, cartId));
    }

    private CartItem requireOwnedItem(Long userId, Long cartId) {
        CartItem item = cartId == null ? null : cartItemMapper.selectById(cartId);
        if (item == null || !userId.equals(item.getUserId())) {
            throw new BusinessException(ResultCode.CART_ITEM_NOT_EXIST);
        }
        return item;
    }

    private Product requireProduct(Long productId) {
        Product product = productId == null ? null : productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_EXIST);
        }
        if (!Integer.valueOf(1).equals(product.getStatus())) {
            throw new BusinessException(ResultCode.PRODUCT_OFF_SHELF);
        }
        return product;
    }

    private ProductSpec requireSpec(Product product, Long specId) {
        if (!Integer.valueOf(1).equals(product.getIsMultiSpec()) && specId == null) {
            return null;
        }
        ProductSpec spec = specId == null ? null : productSpecMapper.selectById(specId);
        if (spec == null || !product.getId().equals(spec.getProductId())) {
            throw new BusinessException(ResultCode.PRODUCT_SPEC_NOT_EXIST);
        }
        return spec;
    }

    private int requireQuantity(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "商品数量必须大于0");
        }
        return quantity;
    }
}
