package com.tcg.user.service;

import com.tcg.common.vo.UserInfoVO;

/**
 * 用户服务接口
 * 提供用户信息管理相关业务逻辑
 *
 * @author TCG Team
 * @version 1.0.0
 */
public interface UserService {

    /**
     * 获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    UserInfoVO getUserInfo(Long userId);

    /**
     * 更新用户信息
     *
     * @param userId  用户ID
     * @param nickname 昵称
     * @param avatarUrl 头像URL
     */
    void updateUserInfo(Long userId, String nickname, String avatarUrl);
}
