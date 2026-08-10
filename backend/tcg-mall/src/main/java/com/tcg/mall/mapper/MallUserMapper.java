package com.tcg.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.common.entity.User;
import org.apache.ibatis.annotations.Mapper;

/** 商城模块读取用户基础信息。 */
@Mapper
public interface MallUserMapper extends BaseMapper<User> {
}
