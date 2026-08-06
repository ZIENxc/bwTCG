package com.tcg.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.common.entity.PointsRule;
import org.apache.ibatis.annotations.Mapper;

/**
 * 积分规则数据访问接口
 * 提供积分规则表的CRUD操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Mapper
public interface PointsRuleMapper extends BaseMapper<PointsRule> {

}
