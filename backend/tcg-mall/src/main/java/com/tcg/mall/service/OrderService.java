package com.tcg.mall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tcg.mall.dto.OrderCreateDTO;
import com.tcg.mall.vo.OrderVO;

/** 用户订单业务。 */
public interface OrderService {
    Long create(Long userId, OrderCreateDTO request);

    IPage<OrderVO> pageUserOrders(Long userId, int page, int size, Integer status);

    IPage<OrderVO> pageMerchantOrders(Long merchantId, int page, int size,
                                      Integer status, String orderNo);

    OrderVO getDetail(Long orderId);

    void cancel(Long userId, Long orderId);
}
