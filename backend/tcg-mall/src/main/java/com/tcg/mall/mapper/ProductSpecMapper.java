package com.tcg.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.common.entity.ProductSpec;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 商品规格数据访问接口
 * 提供商品规格表的CRUD操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Mapper
public interface ProductSpecMapper extends BaseMapper<ProductSpec> {

    @Update("UPDATE product_spec SET stock = stock - #{quantity}, update_time = NOW() "
            + "WHERE id = #{specId} AND deleted = 0 AND stock >= #{quantity}")
    int decrementStock(@Param("specId") Long specId, @Param("quantity") Integer quantity);

    @Update("UPDATE product_spec SET stock = stock + #{quantity}, update_time = NOW() WHERE id = #{specId}")
    int incrementStock(@Param("specId") Long specId, @Param("quantity") Integer quantity);
}
