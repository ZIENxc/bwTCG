package com.tcg.common.context;

import com.tcg.common.enums.UserType;
import lombok.Data;

/**
 * 当前登录用户信息上下文
 * 使用ThreadLocal存储当前请求的用户信息
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
public class UserContext {

    /**
     * 当前用户ThreadLocal
     */
    private static final ThreadLocal<UserContext> CURRENT_USER = new ThreadLocal<>();

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户类型
     */
    private UserType userType;

    /**
     * 用户昵称
     */
    private String nickname;

    /**
     * 设置当前用户
     *
     * @param context 用户上下文
     */
    public static void set(UserContext context) {
        CURRENT_USER.set(context);
    }

    /**
     * 获取当前用户
     *
     * @return 当前用户上下文
     */
    public static UserContext get() {
        return CURRENT_USER.get();
    }

    /**
     * 获取当前用户ID
     *
     * @return 用户ID
     */
    public static Long getUserId() {
        UserContext context = CURRENT_USER.get();
        return context != null ? context.userId : null;
    }

    /**
     * 获取当前用户类型
     *
     * @return 用户类型
     */
    public static UserType getUserType() {
        UserContext context = CURRENT_USER.get();
        return context != null ? context.userType : null;
    }

    /**
     * 清除当前用户（防止内存泄漏）
     */
    public static void clear() {
        CURRENT_USER.remove();
    }
}