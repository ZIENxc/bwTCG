package com.tcg.common.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 登录响应VO
 * 返回登录成功后的信息
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
@Schema(description = "登录响应")
public class LoginVO {

    /**
     * JWT Token
     */
    @Schema(description = "JWT Token")
    private String token;

    /**
     * Token类型
     */
    @Schema(description = "Token类型")
    private String tokenType = "Bearer";

    /**
     * 过期时间（秒）
     */
    @Schema(description = "过期时间（秒）")
    private Long expiresIn;

    /**
     * 用户信息
     */
    @Schema(description = "用户信息")
    private UserInfoVO userInfo;
}