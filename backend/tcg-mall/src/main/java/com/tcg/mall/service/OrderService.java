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

    /** 处理微信商城订单支付回调。 */
    void handlePaymentCallback(String orderNo, String transactionId,
                               Long paidAmountCents, String attach);

    /** 关闭超时未支付订单并释放库存。 */
    int closeExpiredUnpaidOrders(java.time.LocalDateTime cutoff);

    /** 用户提交退款申请。 */
    void requestRefund(Long userId, Long orderId);

    void cancel(Long userId, Long orderId);
}
