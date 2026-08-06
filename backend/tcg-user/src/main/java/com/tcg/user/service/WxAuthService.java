package com.tcg.user.service;

import com.tcg.common.dto.WxLoginDTO;
import com.tcg.common.vo.LoginVO;

/**
 * 微信认证服务接口
 * 提供微信登录相关业务逻辑
 *
 * @author TCG Team
 * @version 1.0.0
 */
public interface WxAuthService {

    /**
     * 微信登录
     * 通过微信登录凭证code换取openid，创建或获取用户，生成Token
     *
     * @param loginDTO 登录请求参数（包含code）
     * @return 登录响应（包含Token和用户信息）
     */
    LoginVO wxLogin(WxLoginDTO loginDTO);
}
