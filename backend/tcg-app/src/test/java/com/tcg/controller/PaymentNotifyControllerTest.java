package com.tcg.controller;

import com.tcg.activity.service.EnrollmentService;
import com.tcg.common.service.WechatPayService;
import com.tcg.mall.service.OrderService;
import com.wechat.pay.java.service.refund.model.Amount;
import com.wechat.pay.java.service.refund.model.RefundNotification;
import com.wechat.pay.java.service.refund.model.Status;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PaymentNotifyControllerTest {

    @Test
    void shouldRouteMallRefundNotificationByRefundNumberPrefix() throws Exception {
        WechatPayService payService = mock(WechatPayService.class);
        EnrollmentService enrollmentService = mock(EnrollmentService.class);
        OrderService orderService = mock(OrderService.class);
        PaymentNotifyController controller = new PaymentNotifyController(
                payService, enrollmentService, orderService);

        RefundNotification notification = new RefundNotification();
        notification.setRefundStatus(Status.SUCCESS);
        notification.setOutRefundNo("ORDREFORD123");
        notification.setOutTradeNo("ORD123");
        Amount amount = new Amount();
        amount.setRefund(100L);
        amount.setCurrency("CNY");
        notification.setAmount(amount);
        when(payService.parseRefundNotification(any(), any(), any(), any(), any(), any()))
                .thenReturn(notification);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContent("{}".getBytes(StandardCharsets.UTF_8));
        Map<String, Object> response = controller.notifyRefund(request);

        assertEquals("SUCCESS", response.get("code"));
        verify(orderService).completeRefundByOrderNo("ORD123", 100L);
    }
}
