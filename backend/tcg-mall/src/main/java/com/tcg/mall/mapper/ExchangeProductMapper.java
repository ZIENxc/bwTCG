package com.tcg.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.common.entity.ExchangeProduct;
import org.apache.ibatis.annotations.Mapper;

/**
 * 兑换商品数据访问接口
 * 提供兑换商品表的CRUD操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Mapper
public interface ExchangeProductMapper extends BaseMapper<ExchangeProduct> {

}
