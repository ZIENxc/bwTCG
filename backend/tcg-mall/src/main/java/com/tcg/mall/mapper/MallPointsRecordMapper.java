package com.tcg.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.common.entity.PointsRecord;
import org.apache.ibatis.annotations.Mapper;

/** 商城模块积分流水数据访问接口。 */
@Mapper
public interface MallPointsRecordMapper extends BaseMapper<PointsRecord> {
}
