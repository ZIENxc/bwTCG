package com.tcg.user.controller;

import com.tcg.common.context.UserContext;
import com.tcg.common.entity.UserAddress;
import com.tcg.common.result.R;
import com.tcg.user.service.UserAddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户收货地址控制器
 * 提供收货地址管理相关接口
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/address")
@RequiredArgsConstructor
@Tag(name = "收货地址", description = "用户收货地址管理接口")
public class UserAddressController {

    private final UserAddressService userAddressService;

    /**
     * 获取用户所有收货地址
     *
     * @return 收货地址列表
     */
    @GetMapping("/list")
    @Operation(summary = "获取收货地址列表", description = "获取当前登录用户的所有收货地址")
    public R<List<UserAddress>> listAddresses() {
        Long userId = UserContext.getUserId();
        List<UserAddress> addresses = userAddressService.listAddresses(userId);
        return R.ok(addresses);
    }

    /**
     * 新增收货地址
     *
     * @param address 收货地址信息
     * @return 操作结果
     */
    @PostMapping("/add")
    @Operation(summary = "新增收货地址", description = "新增一个收货地址")
    public R<Void> addAddress(@RequestBody UserAddress address) {
        Long userId = UserContext.getUserId();
        userAddressService.addAddress(userId, address);
        return R.ok();
    }

    /**
     * 更新收货地址
     *
     * @param address 收货地址信息
     * @return 操作结果
     */
    @PutMapping("/update")
    @Operation(summary = "更新收货地址", description = "更新指定收货地址信息")
    public R<Void> updateAddress(@RequestBody UserAddress address) {
        Long userId = UserContext.getUserId();
        userAddressService.updateAddress(userId, address);
        return R.ok();
    }

    /**
     * 删除收货地址
     *
     * @param addressId 地址ID
     * @return 操作结果
     */
    @DeleteMapping("/{addressId}")
    @Operation(summary = "删除收货地址", description = "删除指定收货地址")
    public R<Void> deleteAddress(
            @Parameter(description = "地址ID") @PathVariable Long addressId) {
        Long userId = UserContext.getUserId();
        userAddressService.deleteAddress(userId, addressId);
        return R.ok();
    }

    /**
     * 设置默认收货地址
     *
     * @param addressId 地址ID
     * @return 操作结果
     */
    @PutMapping("/{addressId}/default")
    @Operation(summary = "设置默认收货地址", description = "将指定收货地址设为默认")
    public R<Void> setDefaultAddress(
            @Parameter(description = "地址ID") @PathVariable Long addressId) {
        Long userId = UserContext.getUserId();
        userAddressService.setDefaultAddress(userId, addressId);
        return R.ok();
    }
}
