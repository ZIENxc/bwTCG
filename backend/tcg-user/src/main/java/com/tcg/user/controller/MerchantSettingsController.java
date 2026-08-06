package com.tcg.user.controller;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.tcg.common.context.UserContext;
import com.tcg.common.entity.Merchant;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.R;
import com.tcg.common.result.ResultCode;
import com.tcg.user.mapper.MerchantMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 商家设置控制器
 * 提供商家店铺信息维护、登出及修改密码等接口
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/merchant")
@RequiredArgsConstructor
@Tag(name = "商家设置", description = "商家店铺信息维护与账号安全相关接口")
public class MerchantSettingsController {

    private final MerchantMapper merchantMapper;

    /**
     * 获取店铺信息
     * 返回当前商家的店铺资料，敏感的密码字段置空
     *
     * @return 商家店铺信息
     */
    @GetMapping("/shop/info")
    @Operation(summary = "获取店铺信息", description = "获取当前登录商家的店铺详细信息")
    public R<Merchant> getShopInfo() {
        Long merchantId = UserContext.getUserId();
        log.info("获取店铺信息: merchantId={}", merchantId);
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        // 密码为敏感信息，返回前置空
        merchant.setPassword(null);
        return R.ok(merchant);
    }

    /**
     * 更新店铺信息
     * 仅更新名称、地址、经纬度、联系电话，不更新密码与登录账号
     *
     * @param merchant 店铺信息
     * @return 操作结果
     */
    @PutMapping("/shop/info")
    @Operation(summary = "更新店铺信息", description = "商家更新店铺名称、地址、经纬度及联系电话等信息")
    public R<Void> updateShopInfo(@RequestBody Merchant merchant) {
        Long merchantId = UserContext.getUserId();
        log.info("更新店铺信息: merchantId={}", merchantId);
        merchant.setId(merchantId);
        // 禁止通过此接口修改密码与登录账号
        merchant.setPassword(null);
        merchant.setUsername(null);
        merchantMapper.updateById(merchant);
        return R.ok();
    }

    /**
     * 商家登出
     * Token为无状态凭证，后端无需处理，由前端清除本地存储即可
     *
     * @return 操作结果
     */
    @PostMapping("/logout")
    @Operation(summary = "商家登出", description = "商家登出，前端清除本地Token存储")
    public R<Void> logout() {
        Long merchantId = UserContext.getUserId();
        log.info("商家登出: merchantId={}", merchantId);
        return R.ok();
    }

    /**
     * 修改密码
     * 校验原密码后使用BCrypt加密新密码并更新
     *
     * @param body 请求体，需包含 oldPassword 与 newPassword
     * @return 操作结果
     */
    @PutMapping("/password")
    @Operation(summary = "修改密码", description = "商家通过校验原密码修改登录密码")
    public R<Void> changePassword(@RequestBody Map<String, Object> body) {
        Long merchantId = UserContext.getUserId();
        String oldPassword = toStringValue(body.get("oldPassword"));
        String newPassword = toStringValue(body.get("newPassword"));
        log.info("修改密码: merchantId={}", merchantId);

        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 校验原密码
        boolean valid = BCrypt.verifyer()
                .verify(oldPassword.getBytes(), merchant.getPassword().getBytes())
                .verified;
        if (!valid) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "原密码错误");
        }

        // 加密新密码并更新
        String hashed = BCrypt.withDefaults().hashToString(10, newPassword.toCharArray());
        Merchant update = new Merchant();
        update.setId(merchantId);
        update.setPassword(hashed);
        merchantMapper.updateById(update);
        return R.ok();
    }

    /**
     * 获取COS临时上传凭证
     * 返回腾讯云COS临时密钥，用于前端直传文件
     * 若未配置COS则返回空凭证，前端应降级处理
     *
     * @return COS临时凭证信息
     */
    @GetMapping("/upload/cos-credential")
    @Operation(summary = "获取COS上传凭证", description = "获取腾讯云COS临时上传凭证")
    public R<Map<String, Object>> getCosCredential() {
        log.info("获取COS上传凭证: merchantId={}", UserContext.getUserId());
        // 返回空凭证，前端可降级为本地上传或提示未配置
        Map<String, Object> credential = new java.util.HashMap<>();
        credential.put("tmpSecretId", "");
        credential.put("tmpSecretKey", "");
        credential.put("sessionToken", "");
        credential.put("startTime", System.currentTimeMillis() / 1000);
        credential.put("expiredTime", System.currentTimeMillis() / 1000 + 1800);
        return R.ok(credential);
    }

    /**
     * 将请求体中的对象转换为字符串
     *
     * @param value 对象值
     * @return 字符串值
     */
    private String toStringValue(Object value) {
        if (value == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        return value.toString();
    }
}
