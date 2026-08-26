package com.tcg.mall.task;

import com.tcg.common.constant.CommonConstants;
import com.tcg.mall.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/** 定期关闭超时未支付订单并释放已预占库存。 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderExpireTask {

    private final OrderService orderService;

    @Scheduled(fixedDelay = 60_000L)
    public void closeExpiredOrders() {
        int closed = orderService.closeExpiredUnpaidOrders(
                LocalDateTime.now().minusMinutes(CommonConstants.ORDER_PAYMENT_TIMEOUT_MINUTES));
        if (closed > 0) {
            log.info("关闭超时未支付商城订单: count={}", closed);
        }
    }
}
