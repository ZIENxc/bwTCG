package com.tcg.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.common.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 商品数据访问接口
 * 提供商品表的CRUD操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    @Update("UPDATE product SET total_stock = total_stock - #{quantity}, update_time = NOW() "
            + "WHERE id = #{productId} AND status = 1 AND deleted = 0 AND total_stock >= #{quantity}")
    int decrementStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);

    @Update("UPDATE product SET total_stock = total_stock + #{quantity}, update_time = NOW() WHERE id = #{productId}")
    int incrementStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);
}
