package com.tcg.user.service.impl;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tcg.common.dto.MerchantLoginDTO;
import com.tcg.common.entity.Merchant;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.ResultCode;
import com.tcg.common.util.JwtUtil;
import com.tcg.common.vo.LoginVO;
import com.tcg.common.vo.MerchantInfoVO;
import com.tcg.common.vo.UserInfoVO;
import com.tcg.user.mapper.MerchantMapper;
import com.tcg.user.service.MerchantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

/**
 * 商家服务实现类
 * 实现商家登录业务逻辑
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantServiceImpl implements MerchantService {

    private final MerchantMapper merchantMapper;
    private final JwtUtil jwtUtil;

    /**
     * 商家登录实现
     * 1. 根据用户名查询商家
     * 2. 使用BCrypt验证密码
     * 3. 生成商家Token
     *
     * @param loginDTO 登录请求参数
     * @return 登录响应
     */
    @Override
    public LoginVO login(MerchantLoginDTO loginDTO) {
        log.info("商家登录开始: username={}", loginDTO.getUsername());

        // 1. 根据用户名查询商家
        Merchant merchant = merchantMapper.selectOne(
                new LambdaQueryWrapper<Merchant>()
                        .eq(Merchant::getUsername, loginDTO.getUsername())
        );

        if (merchant == null) {
            log.warn("商家不存在: username={}", loginDTO.getUsername());
            throw new BusinessException(ResultCode.LOGIN_FAIL);
        }

        // 2. 使用BCrypt验证密码
        boolean passwordValid = BCrypt.verifyer()
                .verify(loginDTO.getPassword().getBytes(StandardCharsets.UTF_8),
                        merchant.getPassword().getBytes(StandardCharsets.UTF_8))
                .verified;

        if (!passwordValid) {
            log.warn("密码错误: username={}", loginDTO.getUsername());
            throw new BusinessException(ResultCode.LOGIN_FAIL);
        }

        log.info("商家登录成功: merchantId={}", merchant.getId());

        // 3. 生成商家Token
        String token = jwtUtil.generateMerchantToken(merchant.getId(), merchant.getUsername());

        // 4. 构建登录响应
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setExpiresIn(jwtUtil.getExpireSeconds());

        // 商家信息也放在userInfo中返回
        UserInfoVO userInfoVO = new UserInfoVO();
        userInfoVO.setId(merchant.getId());
        userInfoVO.setNickname(merchant.getName());
        loginVO.setUserInfo(userInfoVO);

        return loginVO;
    }

    /**
     * 获取当前登录商家信息
     *
     * @param merchantId 商家ID
     * @return 商家信息
     */
    @Override
    public MerchantInfoVO getMerchantInfo(Long merchantId) {
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        MerchantInfoVO vo = new MerchantInfoVO();
        vo.setId(merchant.getId());
        vo.setUsername(merchant.getUsername());
        vo.setShopName(merchant.getName());
        vo.setPhone(merchant.getPhone());
        vo.setAddress(merchant.getAddress());
        return vo;
    }
}
