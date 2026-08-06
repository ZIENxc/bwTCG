package com.tcg.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.common.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户收货地址数据访问接口
 * 提供用户收货地址表的CRUD操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Mapper
public interface UserAddressMapper extends BaseMapper<UserAddress> {

}
