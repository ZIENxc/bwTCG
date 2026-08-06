package com.tcg.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tcg.common.dto.WxLoginDTO;
import com.tcg.common.entity.User;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.ResultCode;
import com.tcg.common.util.JwtUtil;
import com.tcg.common.util.WxApiUtil;
import com.tcg.common.vo.LoginVO;
import com.tcg.common.vo.UserInfoVO;
import com.tcg.user.mapper.UserMapper;
import com.tcg.user.service.WxAuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 微信认证服务实现类
 * 实现微信登录业务逻辑
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WxAuthServiceImpl implements WxAuthService {

    private final WxApiUtil wxApiUtil;
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    /**
     * 微信登录实现
     * 1. 通过code调用微信API获取openid
     * 2. 查询用户是否存在，不存在则创建新用户
     * 3. 生成JWT Token
     *
     * @param loginDTO 登录请求参数
     * @return 登录响应
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO wxLogin(WxLoginDTO loginDTO) {
        log.info("微信登录开始: code={}", loginDTO.getCode());

        // 1. 调用微信API换取openid
        WxApiUtil.WxLoginResult wxLoginResult = wxApiUtil.code2Session(loginDTO.getCode());
        String openid = wxLoginResult.getOpenid();
        log.info("微信API调用成功: openid={}", openid);

        // 2. 查询用户是否存在
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getOpenid, openid)
        );

        // 3. 不存在则创建新用户
        if (user == null) {
            log.info("新用户创建: openid={}", openid);
            user = createNewUser(openid);
        } else {
            // 检查用户状态
            if (user.getStatus() != 1) {
                throw new BusinessException(ResultCode.USER_DISABLED);
            }
            log.info("老用户登录: userId={}", user.getId());
        }

        // 4. 生成JWT Token
        String token = jwtUtil.generateUserToken(user.getId(), user.getNickname());
        log.info("Token生成成功: userId={}", user.getId());

        // 5. 构建登录响应
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setExpiresIn(jwtUtil.getExpireSeconds());
        loginVO.setUserInfo(convertToUserInfoVO(user));

        log.info("微信登录完成: userId={}", user.getId());
        return loginVO;
    }

    /**
     * 创建新用户
     *
     * @param openid 微信openid
     * @return 新创建的用户
     */
    private User createNewUser(String openid) {
        User user = new User();
        user.setOpenid(openid);
        user.setNickname("TCG玩家" + openid.substring(openid.length() - 4));
        user.setTotalPoints(0);
        user.setAvailablePoints(0);
        user.setStatus(1);
        userMapper.insert(user);
        return user;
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
