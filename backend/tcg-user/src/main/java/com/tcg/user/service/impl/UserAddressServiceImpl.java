package com.tcg.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.tcg.common.entity.UserAddress;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.ResultCode;
import com.tcg.user.mapper.UserAddressMapper;
import com.tcg.user.service.UserAddressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户收货地址服务实现类
 * 实现收货地址管理业务逻辑
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserAddressServiceImpl implements UserAddressService {

    private final UserAddressMapper userAddressMapper;

    /**
     * 获取用户所有收货地址
     *
     * @param userId 用户ID
     * @return 收货地址列表
     */
    @Override
    public List<UserAddress> listAddresses(Long userId) {
        return userAddressMapper.selectList(
                new LambdaQueryWrapper<UserAddress>()
                        .eq(UserAddress::getUserId, userId)
                        .orderByDesc(UserAddress::getIsDefault)
                        .orderByDesc(UserAddress::getCreateTime)
        );
    }

    /**
     * 新增收货地址
     *
     * @param userId  用户ID
     * @param address 收货地址信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addAddress(Long userId, UserAddress address) {
        address.setUserId(userId);

        // 如果设置为默认地址，先取消其他默认地址
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            clearDefaultAddress(userId);
        }

        userAddressMapper.insert(address);
        log.info("新增收货地址: userId={}, addressId={}", userId, address.getId());
    }

    /**
     * 更新收货地址
     *
     * @param userId  用户ID
     * @param address 收货地址信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(Long userId, UserAddress address) {
        UserAddress existing = userAddressMapper.selectById(address.getId());
        if (existing == null || !existing.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ADDRESS_NOT_EXIST);
        }

        // 如果设置为默认地址，先取消其他默认地址
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            clearDefaultAddress(userId);
        }

        address.setUserId(userId);
        userAddressMapper.updateById(address);
        log.info("更新收货地址: userId={}, addressId={}", userId, address.getId());
    }

    /**
     * 删除收货地址
     *
     * @param userId    用户ID
     * @param addressId 地址ID
     */
    @Override
    public void deleteAddress(Long userId, Long addressId) {
        UserAddress existing = userAddressMapper.selectById(addressId);
        if (existing == null || !existing.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ADDRESS_NOT_EXIST);
        }

        userAddressMapper.deleteById(addressId);
        log.info("删除收货地址: userId={}, addressId={}", userId, addressId);
    }

    /**
     * 设置默认收货地址
     *
     * @param userId    用户ID
     * @param addressId 地址ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultAddress(Long userId, Long addressId) {
        UserAddress existing = userAddressMapper.selectById(addressId);
        if (existing == null || !existing.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ADDRESS_NOT_EXIST);
        }

        // 取消所有默认地址
        clearDefaultAddress(userId);

        // 设置新的默认地址
        userAddressMapper.update(null,
                new LambdaUpdateWrapper<UserAddress>()
                        .eq(UserAddress::getId, addressId)
                        .set(UserAddress::getIsDefault, 1)
        );

        log.info("设置默认收货地址: userId={}, addressId={}", userId, addressId);
    }

    /**
     * 清除用户所有默认地址
     *
     * @param userId 用户ID
     */
    private void clearDefaultAddress(Long userId) {
        userAddressMapper.update(null,
                new LambdaUpdateWrapper<UserAddress>()
                        .eq(UserAddress::getUserId, userId)
                        .eq(UserAddress::getIsDefault, 1)
                        .set(UserAddress::getIsDefault, 0)
        );
    }
}
