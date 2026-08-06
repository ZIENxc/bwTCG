package com.tcg.user.controller;

import com.tcg.common.dto.WxLoginDTO;
import com.tcg.common.result.R;
import com.tcg.common.vo.LoginVO;
import com.tcg.user.service.WxAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 微信认证控制器
 * 提供微信登录相关接口
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/wx")
@RequiredArgsConstructor
@Tag(name = "微信认证", description = "微信小程序登录相关接口")
public class WxAuthController {

    private final WxAuthService wxAuthService;

    /**
     * 微信登录接口
     * 用户在微信小程序中调用wx.login获取code，发送到后端换取用户信息和Token
     *
     * @param loginDTO 登录请求参数
     * @return 登录成功后的Token和用户信息
     */
    @PostMapping("/login")
    @Operation(summary = "微信登录", description = "通过微信登录凭证code换取openid，实现登录或注册")
    public R<LoginVO> wxLogin(@Valid @RequestBody WxLoginDTO loginDTO) {
        log.info("收到微信登录请求");
        LoginVO loginVO = wxAuthService.wxLogin(loginDTO);
        return R.ok(loginVO);
    }
}
