package com.tcg.common.util;

import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.ResultCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Base64;

/** 报名核销码生成与解析工具，使用 HMAC 签名防止伪造。 */
@Component
public class CheckinCodeUtil {

    private static final String PREFIX = "TCG-CHECKIN-";
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private final String secret;

    public CheckinCodeUtil(
            @Value("${tcg.checkin-code.secret:blackwood-checkin-2026-default-secret}") String secret) {
        this.secret = secret;
    }

    public String generate(Long activityId, Long enrollmentId, Long userId) {
        String payload = activityId + ":" + enrollmentId + ":" + userId;
        return PREFIX + encode(payload) + "-" + encode(sign(payload));
    }

    /**
     * 解析核销码。
     *
     * @return [activityId, enrollmentId, userId]
     */
    public Long[] parse(String code) {
        if (code == null || !code.startsWith(PREFIX)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "核销码无效");
        }
        String body = code.substring(PREFIX.length());
        int separator = body.lastIndexOf('-');
        if (separator <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "核销码无效");
        }
        try {
            String payload = decode(body.substring(0, separator));
            String signature = decode(body.substring(separator + 1));
            if (!constantTimeEquals(signature, sign(payload))) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "核销码无效");
            }
            String[] parts = payload.split(":", 3);
            if (parts.length != 3) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "核销码无效");
            }
            return new Long[] {Long.valueOf(parts[0]), Long.valueOf(parts[1]), Long.valueOf(parts[2])};
        } catch (IllegalArgumentException e) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "核销码无效");
        }
    }

    private String sign(String payload) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("核销码签名初始化失败", e);
        }
    }

    private String encode(String value) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private String decode(String value) {
        return new String(Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8);
    }

    private boolean constantTimeEquals(String left, String right) {
        if (left == null || right == null || left.length() != right.length()) {
            return false;
        }
        int result = 0;
        for (int index = 0; index < left.length(); index++) {
            result |= left.charAt(index) ^ right.charAt(index);
        }
        return result == 0;
    }
}
