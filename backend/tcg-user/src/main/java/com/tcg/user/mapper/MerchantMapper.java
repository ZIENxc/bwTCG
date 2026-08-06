package com.tcg.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.common.entity.Merchant;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商家数据访问接口
 * 提供商家表的CRUD操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Mapper
public interface MerchantMapper extends BaseMapper<Merchant> {

}
