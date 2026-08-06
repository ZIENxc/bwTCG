package com.tcg.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.common.entity.Order;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单数据访问接口
 * 提供订单表的CRUD操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {

}
