package com.tcg.user.controller;

import com.tcg.common.context.UserContext;
import com.tcg.common.result.R;
import com.tcg.common.vo.UserInfoVO;
import com.tcg.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 用户信息控制器
 * 提供用户信息管理相关接口
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户信息管理相关接口")
public class UserController {

    private final UserService userService;

    /**
     * 获取当前登录用户信息
     *
     * @return 用户信息
     */
    @GetMapping("/info")
    @Operation(summary = "获取用户信息", description = "获取当前登录用户的详细信息")
    public R<UserInfoVO> getUserInfo() {
        Long userId = UserContext.getUserId();
        log.info("获取用户信息: userId={}", userId);
        UserInfoVO userInfoVO = userService.getUserInfo(userId);
        return R.ok(userInfoVO);
    }

    /**
     * 更新用户信息
     *
     * @param nickname  昵称
     * @param avatarUrl 头像URL
     * @return 操作结果
     */
    @PutMapping("/info")
    @Operation(summary = "更新用户信息", description = "更新当前登录用户的昵称和头像")
    public R<Void> updateUserInfo(
            @Parameter(description = "昵称") @RequestParam(required = false) String nickname,
            @Parameter(description = "头像URL") @RequestParam(required = false) String avatarUrl) {
        Long userId = UserContext.getUserId();
        log.info("更新用户信息: userId={}", userId);
        userService.updateUserInfo(userId, nickname, avatarUrl);
        return R.ok();
    }
}
