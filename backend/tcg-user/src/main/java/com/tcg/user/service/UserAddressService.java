package com.tcg.user.service;

import com.tcg.common.entity.UserAddress;

import java.util.List;

/**
 * 用户收货地址服务接口
 * 提供收货地址管理相关业务逻辑
 *
 * @author TCG Team
 * @version 1.0.0
 */
public interface UserAddressService {

    /**
     * 获取用户所有收货地址
     *
     * @param userId 用户ID
     * @return 收货地址列表
     */
    List<UserAddress> listAddresses(Long userId);

    /**
     * 新增收货地址
     *
     * @param userId    用户ID
     * @param address   收货地址信息
     */
    void addAddress(Long userId, UserAddress address);

    /**
     * 更新收货地址
     *
     * @param userId  用户ID
     * @param address 收货地址信息
     */
    void updateAddress(Long userId, UserAddress address);

    /**
     * 删除收货地址
     *
     * @param userId    用户ID
     * @param addressId 地址ID
     */
    void deleteAddress(Long userId, Long addressId);

    /**
     * 设置默认收货地址
     *
     * @param userId    用户ID
     * @param addressId 地址ID
     */
    void setDefaultAddress(Long userId, Long addressId);
}
