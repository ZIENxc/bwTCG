package com.tcg.common.service;

import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.ResultCode;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import com.wechat.pay.java.core.notification.NotificationParser;
import com.wechat.pay.java.core.notification.RequestParam;
import com.wechat.pay.java.service.payments.jsapi.JsapiServiceExtension;
import com.wechat.pay.java.service.payments.jsapi.model.Amount;
import com.wechat.pay.java.service.payments.jsapi.model.Payer;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayRequest;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayWithRequestPaymentResponse;
import com.wechat.pay.java.service.payments.model.Transaction;
import com.wechat.pay.java.service.refund.RefundService;
import com.wechat.pay.java.service.refund.model.RefundNotification;
import com.wechat.pay.java.service.refund.model.AmountReq;
import com.wechat.pay.java.service.refund.model.CreateRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 微信支付 APIv3 服务。
 *
 * <p>通过商户证书、商户号、AppID 和 APIv3 Key 创建 JSAPI 支付参数，并解析支付成功回调。</p>
 */
@Slf4j
@Component
public class WechatPayService {

    private final boolean enabled;
    private final String appId;
    private final String mchId;
    private final String merchantSerialNumber;
    private final String merchantPrivateKey;
    private final String apiV3Key;
    private final String notifyUrl;
    private final String refundNotifyUrl;
    private volatile RSAAutoCertificateConfig config;

    public WechatPayService(
            @Value("${tcg.wechat-pay.enabled:false}") boolean enabled,
            @Value("${tcg.wechat-pay.app-id:}") String appId,
            @Value("${tcg.wechat-pay.mch-id:}") String mchId,
            @Value("${tcg.wechat-pay.merchant-serial-number:}") String merchantSerialNumber,
            @Value("${tcg.wechat-pay.merchant-private-key:}") String merchantPrivateKey,
            @Value("${tcg.wechat-pay.api-v3-key:}") String apiV3Key,
            @Value("${tcg.wechat-pay.notify-url:}") String notifyUrl,
            @Value("${tcg.wechat-pay.refund-notify-url:}") String refundNotifyUrl) {
        this.enabled = enabled;
        this.appId = appId;
        this.mchId = mchId;
        this.merchantSerialNumber = merchantSerialNumber;
        this.merchantPrivateKey = merchantPrivateKey;
        this.apiV3Key = apiV3Key;
        this.notifyUrl = notifyUrl;
        this.refundNotifyUrl = refundNotifyUrl;
    }

    public boolean isEnabled() {
        return enabled;
    }

    /** 校验支付回调是否属于当前商户和小程序。 */
    public boolean matchesMerchant(String transactionAppId, String transactionMchId) {
        return appId != null && appId.equals(transactionAppId)
                && mchId != null && mchId.equals(transactionMchId);
    }

    /**
     * 创建小程序 JSAPI 支付参数。
     *
     * @param openId     用户 openid
     * @param outTradeNo 商户订单号
     * @param description 商品描述
     * @param totalCents 支付金额（分）
     * @param attach     附加数据
     * @return wx.requestPayment 所需参数
     */
    public Map<String, Object> prepay(String openId, String outTradeNo, String description,
                                      long totalCents, String attach) {
        if (!enabled) {
            throw new BusinessException(ResultCode.PAYMENT_FAIL, "微信支付未配置");
        }
        try {
            PrepayRequest request = new PrepayRequest();
            request.setAppid(appId);
            request.setMchid(mchId);
            request.setDescription(description);
            request.setOutTradeNo(outTradeNo);
            request.setNotifyUrl(notifyUrl);
            request.setAttach(attach);

            Payer payer = new Payer();
            payer.setOpenid(openId);
            request.setPayer(payer);

            Amount amount = new Amount();
            amount.setTotal(Math.toIntExact(totalCents));
            amount.setCurrency("CNY");
            request.setAmount(amount);

            JsapiServiceExtension extension = new JsapiServiceExtension.Builder()
                    .config(getConfig())
                    .build();
            PrepayWithRequestPaymentResponse response = extension.prepayWithRequestPayment(request);

            Map<String, Object> params = new LinkedHashMap<>();
            params.put("appId", response.getAppId());
            params.put("timeStamp", response.getTimeStamp());
            params.put("nonceStr", response.getNonceStr());
            params.put("package", response.getPackageVal());
            params.put("signType", response.getSignType());
            params.put("paySign", response.getPaySign());
            return params;
        } catch (BusinessException e) {
            throw e;
        } catch (ArithmeticException e) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "支付金额超出限制");
        } catch (Exception e) {
            log.error("创建微信支付订单失败: outTradeNo={}", outTradeNo, e);
            throw new BusinessException(ResultCode.PAYMENT_FAIL, "微信支付下单失败");
        }
    }

    /**
     * 发起微信退款申请。微信退款通常是异步完成的，调用成功只代表退款申请已受理。
     *
     * @param outTradeNo     原支付订单号
     * @param transactionId  微信交易号
     * @param totalCents     原支付金额（分）
     * @param outRefundNo    商户退款单号
     * @param reason         退款原因
     */
    public void refund(String outTradeNo, String transactionId, long totalCents,
                       String outRefundNo, String reason) {
        if (!enabled) {
            throw new BusinessException(ResultCode.REFUND_FAIL, "微信退款未配置");
        }
        if (totalCents <= 0 || ((transactionId == null || transactionId.isBlank())
                && (outTradeNo == null || outTradeNo.isBlank()))) {
            throw new BusinessException(ResultCode.REFUND_FAIL, "退款参数无效");
        }
        try {
            CreateRequest request = new CreateRequest();
            if (transactionId != null && !transactionId.isBlank()) {
                request.setTransactionId(transactionId);
            } else {
                request.setOutTradeNo(outTradeNo);
            }
            request.setOutRefundNo(outRefundNo);
            request.setReason(reason == null || reason.isBlank() ? "用户申请退款" : reason);
            if (refundNotifyUrl != null && !refundNotifyUrl.isBlank()) {
                request.setNotifyUrl(refundNotifyUrl);
            }

            AmountReq amount = new AmountReq();
            amount.setRefund(totalCents);
            amount.setTotal(totalCents);
            amount.setCurrency("CNY");
            request.setAmount(amount);

            new RefundService.Builder().config(getConfig()).build().create(request);
        } catch (Exception e) {
            log.error("发起微信退款失败: outTradeNo={}, outRefundNo={}", outTradeNo, outRefundNo, e);
            throw new BusinessException(ResultCode.REFUND_FAIL, "微信退款申请失败");
        }
    }

    /**
     * 解析并验签微信支付回调。
     *
     * @param serial     Wechatpay-Serial
     * @param timestamp  Wechatpay-Timestamp
     * @param nonce      Wechatpay-Nonce
     * @param signature  Wechatpay-Signature
     * @param signType   Wechatpay-Signature-Type
     * @param body       请求体
     * @return 支付交易信息
     */
    public Transaction parsePaymentNotification(String serial, String timestamp, String nonce,
                                                String signature, String signType, String body) {
        if (!enabled) {
            throw new BusinessException(ResultCode.PAYMENT_NOTIFY_FAIL, "微信支付未配置");
        }
        try {
            RequestParam requestParam = new RequestParam.Builder()
                    .serialNumber(serial)
                    .timestamp(timestamp)
                    .nonce(nonce)
                    .signature(signature)
                    .signType(signType)
                    .body(body)
                    .build();
            return new NotificationParser(getConfig()).parse(requestParam, Transaction.class);
        } catch (Exception e) {
            log.error("解析微信支付回调失败", e);
            throw new BusinessException(ResultCode.PAYMENT_NOTIFY_FAIL, "支付回调验签失败");
        }
    }

    /** 解析并验签微信退款结果通知。 */
    public RefundNotification parseRefundNotification(String serial, String timestamp, String nonce,
                                                       String signature, String signType, String body) {
        if (!enabled) {
            throw new BusinessException(ResultCode.PAYMENT_NOTIFY_FAIL, "微信支付未配置");
        }
        try {
            RequestParam requestParam = new RequestParam.Builder()
                    .serialNumber(serial)
                    .timestamp(timestamp)
                    .nonce(nonce)
                    .signature(signature)
                    .signType(signType)
                    .body(body)
                    .build();
            return new NotificationParser(getConfig()).parse(requestParam, RefundNotification.class);
        } catch (Exception e) {
            log.error("解析微信退款回调失败", e);
            throw new BusinessException(ResultCode.PAYMENT_NOTIFY_FAIL, "退款回调验签失败");
        }
    }

    private RSAAutoCertificateConfig getConfig() {
        if (config == null) {
            synchronized (this) {
                if (config == null) {
                    config = new RSAAutoCertificateConfig.Builder()
                            .merchantId(mchId)
                            .privateKey(merchantPrivateKey)
                            .merchantSerialNumber(merchantSerialNumber)
                            .apiV3Key(apiV3Key)
                            .build();
                }
            }
        }
        return config;
    }
}
