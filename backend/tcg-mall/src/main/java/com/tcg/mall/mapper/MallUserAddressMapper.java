package com.tcg.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.common.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;

/** 商城模块读取用户地址。 */
@Mapper
public interface MallUserAddressMapper extends BaseMapper<UserAddress> {
}
