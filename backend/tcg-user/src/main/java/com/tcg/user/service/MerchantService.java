package com.tcg.user.service;

import com.tcg.common.dto.MerchantLoginDTO;
import com.tcg.common.vo.LoginVO;
import com.tcg.common.vo.MerchantInfoVO;

/**
 * 商家服务接口
 * 提供商家登录相关业务逻辑
 *
 * @author TCG Team
 * @version 1.0.0
 */
public interface MerchantService {

    /**
     * 商家登录
     *
     * @param loginDTO 登录请求参数（包含用户名和密码）
     * @return 登录响应（包含Token和商家信息）
     */
    LoginVO login(MerchantLoginDTO loginDTO);

    /**
     * 获取当前登录商家信息
     *
     * @param merchantId 商家ID
     * @return 商家信息
     */
    MerchantInfoVO getMerchantInfo(Long merchantId);
}
