package com.tcg.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.tcg.common.entity.User;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.ResultCode;
import com.tcg.common.vo.UserInfoVO;
import com.tcg.user.mapper.UserMapper;
import com.tcg.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现类
 * 实现用户信息管理业务逻辑
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    /**
     * 获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息VO
     */
    @Override
    public UserInfoVO getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        return convertToUserInfoVO(user);
    }

    /**
     * 更新用户信息
     *
     * @param userId    用户ID
     * @param nickname  昵称
     * @param avatarUrl 头像URL
     */
    @Override
    public void updateUserInfo(Long userId, String nickname, String avatarUrl) {
        userMapper.update(null,
                new LambdaUpdateWrapper<User>()
                        .eq(User::getId, userId)
                        .set(nickname != null, User::getNickname, nickname)
                        .set(avatarUrl != null, User::getAvatarUrl, avatarUrl)
        );
        log.info("用户信息更新成功: userId={}", userId);
    }

    /**
     * 转换为用户信息VO
     *
     * @param user 用户实体
     * @return 用户信息VO
     */
    private UserInfoVO convertToUserInfoVO(User user) {
        UserInfoVO vo = new UserInfoVO();
        vo.setId(user.getId());
        vo.setNickname(user.getNickname());
        vo.setAvatarUrl(user.getAvatarUrl());
        vo.setPhone(user.getPhone());
        vo.setTotalPoints(user.getTotalPoints());
        vo.setAvailablePoints(user.getAvailablePoints());
        vo.setStatus(user.getStatus());
        return vo;
    }
}
