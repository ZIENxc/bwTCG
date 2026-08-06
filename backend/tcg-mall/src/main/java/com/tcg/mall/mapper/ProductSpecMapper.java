package com.tcg.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.common.entity.ProductSpec;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品规格数据访问接口
 * 提供商品规格表的CRUD操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Mapper
public interface ProductSpecMapper extends BaseMapper<ProductSpec> {

}
