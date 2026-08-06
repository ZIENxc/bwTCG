package com.tcg.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 商家登录请求DTO
 * 接收商家登录信息
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
@Schema(description = "商家登录请求")
public class MerchantLoginDTO {

    /**
     * 登录账号
     */
    @NotBlank(message = "账号不能为空")
    @Schema(description = "登录账号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    /**
     * 登录密码
     */
    @NotBlank(message = "密码不能为空")
    @Schema(description = "登录密码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;
}