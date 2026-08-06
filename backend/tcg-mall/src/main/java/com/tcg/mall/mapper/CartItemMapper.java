package com.tcg.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.common.entity.CartItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 购物车数据访问接口
 * 提供购物车表的CRUD操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Mapper
public interface CartItemMapper extends BaseMapper<CartItem> {

}
