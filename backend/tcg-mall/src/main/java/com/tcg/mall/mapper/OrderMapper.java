package com.tcg.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.common.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 订单数据访问接口
 * 提供订单表的CRUD操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    /** 支付结果处理时锁定订单，串行化多个支付尝试的成功通知。 */
    @Select("SELECT * FROM `order` WHERE id = #{orderId} AND deleted = 0 FOR UPDATE")
    Order selectForUpdate(@Param("orderId") Long orderId);

}
