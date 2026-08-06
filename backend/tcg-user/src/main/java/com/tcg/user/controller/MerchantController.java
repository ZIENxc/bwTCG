package com.tcg.user.controller;

import com.tcg.common.context.UserContext;
import com.tcg.common.dto.MerchantLoginDTO;
import com.tcg.common.result.R;
import com.tcg.common.vo.LoginVO;
import com.tcg.common.vo.MerchantInfoVO;
import com.tcg.user.service.MerchantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 商家认证控制器
 * 提供商家登录相关接口
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/merchant")
@RequiredArgsConstructor
@Tag(name = "商家认证", description = "商家登录相关接口")
public class MerchantController {

    private final MerchantService merchantService;

    /**
     * 商家登录接口
     * 商家通过账号密码登录管理后台
     *
     * @param loginDTO 登录请求参数
     * @return 登录成功后的Token和商家信息
     */
    @PostMapping("/login")
    @Operation(summary = "商家登录", description = "商家通过账号密码登录管理后台")
    public R<LoginVO> merchantLogin(@Valid @RequestBody MerchantLoginDTO loginDTO) {
        log.info("收到商家登录请求: username={}", loginDTO.getUsername());
        LoginVO loginVO = merchantService.login(loginDTO);
        return R.ok(loginVO);
    }

    /**
     * 获取当前登录商家信息
     *
     * @return 商家信息
     */
    @GetMapping("/info")
    @Operation(summary = "获取商家信息", description = "获取当前登录商家的基本信息")
    public R<MerchantInfoVO> getMerchantInfo() {
        Long merchantId = UserContext.getUserId();
        MerchantInfoVO info = merchantService.getMerchantInfo(merchantId);
        return R.ok(info);
    }
}
