package com.tcg.mall.service;

import com.tcg.mall.dto.CartItemDTO;
import com.tcg.mall.vo.CartItemVO;

import java.util.List;

/** 用户购物车业务。 */
public interface CartService {
    List<CartItemVO> list(Long userId);

    void add(Long userId, CartItemDTO request);

    void update(Long userId, CartItemDTO request);

    void delete(Long userId, Long cartId);
}
