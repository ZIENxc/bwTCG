package com.tcg.common.interceptor;

import com.tcg.common.context.UserContext;
import com.tcg.common.enums.UserType;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.ResultCode;
import com.tcg.common.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT认证拦截器
 * 校验请求中的JWT Token并设置用户上下文
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    /**
     *  Authorization请求头名称
     */
    private static final String AUTHORIZATION_HEADER = "Authorization";

    /**
     * Token前缀
     */
    private static final String TOKEN_PREFIX = "Bearer ";

    /**
     * 商户管理接口前缀
     */
    private static final String MERCHANT_API_PREFIX = "/api/merchant";

    private final JwtUtil jwtUtil;

    /**
     * 拦截请求，验证JWT Token
     *
     * @param request  HTTP请求
     * @param response HTTP响应
     * @param handler  处理器
     * @return 是否放行
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        UserContext.clear();
        String token = extractToken(request);

        if (token == null || token.isEmpty()) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }

        try {
            Claims claims = jwtUtil.parseToken(token);

            // 设置用户上下文
            UserContext context = new UserContext();
            String userTypeStr = claims.get("userType", String.class);
            UserType userType = UserType.fromCode(userTypeStr);
            if (userType == null) {
                throw new BusinessException(ResultCode.UNAUTHORIZED, "Token用户类型无效");
            }
            if (isMerchantApi(request) && userType != UserType.MERCHANT) {
                throw new BusinessException(ResultCode.FORBIDDEN, "普通用户无权访问商家管理接口");
            }
            if (!isMerchantApi(request) && userType == UserType.MERCHANT) {
                throw new BusinessException(ResultCode.FORBIDDEN, "商家账号无权访问用户业务接口");
            }
            context.setUserType(userType);

            // 根据用户类型设置不同的ID字段
            Long currentUserId;
            if (userType == UserType.USER) {
                currentUserId = claims.get("userId", Long.class);
                context.setNickname(claims.get("nickname", String.class));
            } else {
                currentUserId = claims.get("merchantId", Long.class);
                context.setNickname(claims.get("username", String.class));
            }

            if (currentUserId == null) {
                throw new BusinessException(ResultCode.UNAUTHORIZED, "Token用户信息无效");
            }
            context.setUserId(currentUserId);

            UserContext.set(context);
            log.debug("用户认证成功: userId={}, userType={}", currentUserId, userType);

            return true;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("Token验证异常", e);
            throw new BusinessException(ResultCode.UNAUTHORIZED, "Token验证失败");
        }
    }

    /**
     * 请求完成后清除用户上下文
     *
     * @param request  HTTP请求
     * @param response HTTP响应
     * @param handler  处理器
     * @param ex       异常
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }

    /**
     * 从请求中提取Token
     *
     * @param request HTTP请求
     * @return Token字符串
     */
    private String extractToken(HttpServletRequest request) {
        String authHeader = request.getHeader(AUTHORIZATION_HEADER);
        if (authHeader != null && authHeader.startsWith(TOKEN_PREFIX)) {
            return authHeader.substring(TOKEN_PREFIX.length());
        }
        return null;
    }

    /**
     * 判断当前请求是否属于商户管理接口。
     *
     * @param request HTTP请求
     * @return 是否为商户管理接口
     */
    private boolean isMerchantApi(HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && requestUri.startsWith(contextPath)) {
            requestUri = requestUri.substring(contextPath.length());
        }
        return MERCHANT_API_PREFIX.equals(requestUri)
                || requestUri.startsWith(MERCHANT_API_PREFIX + "/");
    }
}
