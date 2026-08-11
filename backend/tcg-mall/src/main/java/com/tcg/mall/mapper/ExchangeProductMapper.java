package com.tcg.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.common.entity.ExchangeProduct;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 兑换商品数据访问接口
 * 提供兑换商品表的CRUD操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Mapper
public interface ExchangeProductMapper extends BaseMapper<ExchangeProduct> {

    @Update("UPDATE exchange_product SET stock = stock - #{quantity} "
            + "WHERE id = #{id} AND status = 1 AND deleted = 0 AND stock >= #{quantity}")
    int decrementStock(@Param("id") Long id, @Param("quantity") int quantity);
}
