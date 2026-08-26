package com.tcg.controller;

import com.tcg.activity.service.EnrollmentService;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.ResultCode;
import com.tcg.common.service.WechatPayService;
import com.tcg.mall.service.OrderService;
import com.wechat.pay.java.service.payments.model.Transaction;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/** 微信支付回调入口。 */
@Slf4j
@RestController
@RequestMapping("/api/wx-pay")
@RequiredArgsConstructor
public class PaymentNotifyController {

    private final WechatPayService wechatPayService;
    private final EnrollmentService enrollmentService;
    private final OrderService orderService;

    @PostMapping("/notify")
    public Map<String, Object> notify(HttpServletRequest request) throws IOException {
        String body = new String(request.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        String serial = request.getHeader("Wechatpay-Serial");
        String timestamp = request.getHeader("Wechatpay-Timestamp");
        String nonce = request.getHeader("Wechatpay-Nonce");
        String signature = request.getHeader("Wechatpay-Signature");
        String signType = request.getHeader("Wechatpay-Signature-Type");

        try {
            Transaction transaction = wechatPayService.parsePaymentNotification(
                    serial, timestamp, nonce, signature, signType, body);
            if (!wechatPayService.matchesMerchant(transaction.getAppid(), transaction.getMchid())) {
                throw new BusinessException(ResultCode.PAYMENT_NOTIFY_FAIL, "支付商户信息不匹配");
            }
            if (Transaction.TradeStateEnum.SUCCESS.equals(transaction.getTradeState())
                    && transaction.getOutTradeNo() != null) {
                if (transaction.getAmount() == null || transaction.getAmount().getTotal() == null
                        || !"CNY".equalsIgnoreCase(transaction.getAmount().getCurrency())) {
                    throw new BusinessException(ResultCode.PAYMENT_NOTIFY_FAIL, "支付金额信息无效");
                }
                String attach = transaction.getAttach();
                if (attach != null && attach.startsWith("enrollment:")) {
                    enrollmentService.handlePaymentCallback(
                            transaction.getOutTradeNo(), transaction.getTransactionId(),
                            transaction.getAmount().getTotal().longValue(), attach);
                } else if (attach != null && attach.startsWith("order:")) {
                    orderService.handlePaymentCallback(
                            transaction.getOutTradeNo(), transaction.getTransactionId(),
                            transaction.getAmount().getTotal().longValue(), attach);
                } else {
                    throw new BusinessException(ResultCode.PAYMENT_NOTIFY_FAIL, "未识别的支付回调附加数据");
                }
            }
            return Map.of("code", "SUCCESS", "message", "成功");
        } catch (BusinessException e) {
            log.warn("支付回调处理失败: code={}, message={}", e.getCode(), e.getMessage());
            return Map.of("code", "FAIL", "message", e.getMessage());
        } catch (Exception e) {
            log.error("支付回调处理异常", e);
            throw new BusinessException(ResultCode.PAYMENT_NOTIFY_FAIL, "支付回调处理失败");
        }
    }
}
