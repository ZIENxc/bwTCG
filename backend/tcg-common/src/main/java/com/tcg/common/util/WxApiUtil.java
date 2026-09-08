package com.tcg.common.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * 微信API调用工具类
 * 提供与微信服务器交互的功能
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@Component
public class WxApiUtil {

    /**
     * 微信小程序登录接口URL
     */
    private static final String WX_LOGIN_URL = "https://api.weixin.qq.com/sns/jscode2session";

    /**
     * HTTP客户端
     */
    private final OkHttpClient client;

    /**
     * JSON解析器
     */
    private final ObjectMapper objectMapper;

    /**
     * 微信小程序AppID
     */
    @Value("${tcg.wechat.app-id:}")
    private String appId;

    /**
     * 微信小程序AppSecret
     */
    @Value("${tcg.wechat.app-secret:}")
    private String appSecret;

    /**
     * 构造方法
     */
    public WxApiUtil() {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 通过code换取openid和session_key
     *
     * @param code 微信登录凭证code
     * @return 微信登录结果（包含openid等信息）
     */
    public WxLoginResult code2Session(String code) {
        String url = WX_LOGIN_URL
                + "?appid=" + appId
                + "&secret=" + appSecret
                + "&js_code=" + code
                + "&grant_type=authorization_code";

        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                log.error("微信API调用失败，状态码: {}", response.code());
                throw new BusinessException(ResultCode.WX_LOGIN_FAIL, "微信登录接口调用失败");
            }

            ResponseBody responseBodyContent = response.body();
            if (responseBodyContent == null) {
                throw new BusinessException(ResultCode.WX_LOGIN_FAIL, "微信登录接口响应为空");
            }
            String responseBody = responseBodyContent.string();
            JsonNode jsonNode = objectMapper.readTree(responseBody);

            // 检查微信返回的错误码
            if (jsonNode.has("errcode") && jsonNode.get("errcode").asInt() != 0) {
                int errCode = jsonNode.get("errcode").asInt();
                String errMsg = jsonNode.get("errmsg").asText();
                log.error("微信返回错误: errcode={}, errmsg={}", errCode, errMsg);
                throw new BusinessException(ResultCode.WX_LOGIN_FAIL, "微信登录失败: " + errMsg);
            }

            // 解析成功的响应
            String openid = jsonNode.get("openid").asText();
            String sessionKey = jsonNode.get("session_key").asText();
            String unionid = jsonNode.has("unionid") ? jsonNode.get("unionid").asText() : null;

            log.info("微信登录成功: openid={}", openid);

            return new WxLoginResult(openid, sessionKey, unionid);

        } catch (IOException e) {
            log.error("微信API调用异常", e);
            throw new BusinessException(ResultCode.WX_LOGIN_FAIL, "微信登录接口调用异常");
        }
    }

    /**
     * 微信登录结果
     */
    public static class WxLoginResult {
        /**
         * 用户openid
         */
        private final String openid;

        /**
         * 会话密钥
         */
        private final String sessionKey;

        /**
         * 用户unionid（可能为空）
         */
        private final String unionid;

        /**
         * 构造方法
         *
         * @param openid     用户openid
         * @param sessionKey 会话密钥
         * @param unionid    用户unionid
         */
        public WxLoginResult(String openid, String sessionKey, String unionid) {
            this.openid = openid;
            this.sessionKey = sessionKey;
            this.unionid = unionid;
        }

        public String getOpenid() {
            return openid;
        }

        public String getSessionKey() {
            return sessionKey;
        }

        public String getUnionid() {
            return unionid;
        }
    }
}
