package com.tcg.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.common.entity.Enrollment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 报名数据访问接口
 * 提供报名表的CRUD操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Mapper
public interface EnrollmentMapper extends BaseMapper<Enrollment> {

}
