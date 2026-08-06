package com.tcg.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.common.entity.CheckIn;
import org.apache.ibatis.annotations.Mapper;

/**
 * 签到数据访问接口
 * 提供签到记录表的CRUD操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Mapper
public interface CheckInMapper extends BaseMapper<CheckIn> {

}
