package com.tcg.common.interceptor;

import com.tcg.common.context.UserContext;
import com.tcg.common.enums.UserType;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.ResultCode;
import com.tcg.common.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JwtInterceptorTest {

    private final JwtUtil jwtUtil = new JwtUtil(
            "test-jwt-secret-key-for-interceptor-tests", 3600L);
    private final JwtInterceptor interceptor = new JwtInterceptor(jwtUtil);
    private final HttpServletResponse response = mock(HttpServletResponse.class);

    @AfterEach
    void clearContext() {
        UserContext.clear();
    }

    @Test
    void shouldRejectUserTokenForMerchantApi() {
        String token = jwtUtil.generateUserToken(7L, "normal-user");
        HttpServletRequest request = request("/api/merchant/prize/list", token);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> interceptor.preHandle(request, response, new Object()));

        assertEquals(ResultCode.FORBIDDEN.getCode(), exception.getCode());
        assertNull(UserContext.get());
    }

    @Test
    void shouldAllowMerchantTokenForMerchantApi() {
        String token = jwtUtil.generateMerchantToken(9L, "shop-owner");
        HttpServletRequest request = request("/api/merchant/prize/list", token);

        assertTrue(interceptor.preHandle(request, response, new Object()));
        assertEquals(9L, UserContext.getUserId());
        assertEquals(UserType.MERCHANT, UserContext.getUserType());
    }

    @Test
    void shouldAllowUserTokenForUserApi() {
        String token = jwtUtil.generateUserToken(7L, "normal-user");
        HttpServletRequest request = request("/api/order/list", token);

        assertTrue(interceptor.preHandle(request, response, new Object()));
        assertEquals(7L, UserContext.getUserId());
        assertEquals(UserType.USER, UserContext.getUserType());
    }

    @Test
    void shouldRejectMerchantTokenForUserApi() {
        String token = jwtUtil.generateMerchantToken(9L, "shop-owner");
        HttpServletRequest request = request("/api/order/list", token);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> interceptor.preHandle(request, response, new Object()));

        assertEquals(ResultCode.FORBIDDEN.getCode(), exception.getCode());
        assertNull(UserContext.get());
    }

    private HttpServletRequest request(String uri, String token) {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(request.getRequestURI()).thenReturn(uri);
        when(request.getContextPath()).thenReturn("");
        return request;
    }
}
