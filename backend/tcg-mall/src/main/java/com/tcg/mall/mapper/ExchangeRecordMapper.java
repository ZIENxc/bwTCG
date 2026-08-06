package com.tcg.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.common.entity.ExchangeRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 兑换记录数据访问接口
 * 提供兑换记录表的CRUD操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Mapper
public interface ExchangeRecordMapper extends BaseMapper<ExchangeRecord> {

}
