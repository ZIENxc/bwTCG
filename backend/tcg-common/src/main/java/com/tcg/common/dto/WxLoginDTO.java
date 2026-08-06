package com.tcg.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 微信登录请求DTO
 * 接收前端传入的微信登录凭证
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
@Schema(description = "微信登录请求")
public class WxLoginDTO {

    /**
     * 微信登录凭证code
     */
    @NotBlank(message = "登录凭证不能为空")
    @Schema(description = "微信登录凭证code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;
}