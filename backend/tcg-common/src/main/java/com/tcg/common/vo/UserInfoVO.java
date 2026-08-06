package com.tcg.common.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户信息响应VO
 * 返回用户基本信息
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
@Schema(description = "用户信息")
public class UserInfoVO {

    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Long id;

    /**
     * 昵称
     */
    @Schema(description = "昵称")
    private String nickname;

    /**
     * 头像URL
     */
    @Schema(description = "头像URL")
    private String avatarUrl;

    /**
     * 手机号
     */
    @Schema(description = "手机号")
    private String phone;

    /**
     * 累计积分
     */
    @Schema(description = "累计积分")
    private Integer totalPoints;

    /**
     * 可用积分
     */
    @Schema(description = "可用积分")
    private Integer availablePoints;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer status;
}