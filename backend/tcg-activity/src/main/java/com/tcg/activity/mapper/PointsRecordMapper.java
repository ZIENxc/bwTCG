package com.tcg.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.common.entity.PointsRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 积分记录数据访问接口
 * 提供积分记录表的CRUD操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Mapper
public interface PointsRecordMapper extends BaseMapper<PointsRecord> {

    /**
     * 统计用户某日某来源类型的积分获取总数
     *
     * @param userId     用户ID
     * @param sourceType 来源类型
     * @param date       日期
     * @return 积分总数
     */
    @Select("SELECT COALESCE(SUM(points), 0) FROM points_record "
            + "WHERE user_id = #{userId} "
            + "AND source_type = #{sourceType} "
            + "AND DATE(create_time) = #{date} "
            + "AND points > 0 "
            + "AND deleted = 0")
    int sumDailyPointsByType(@Param("userId") Long userId,
                              @Param("sourceType") Integer sourceType,
                              @Param("date") LocalDate date);

    /** 统计指定期限内仍可用且即将过期的积分总额。 */
    @Select("SELECT COALESCE(SUM(points), 0) FROM points_record "
            + "WHERE user_id = #{userId} AND expired = 0 AND points > 0 "
            + "AND expire_time > NOW() AND expire_time < #{deadline} AND deleted = 0")
    int sumExpiringPoints(@Param("userId") Long userId,
                          @Param("deadline") LocalDateTime deadline);

    /** 统计当前仍受保护的正向积分批次，用于按先进先出原则计算实际到期余额。 */
    @Select("SELECT COALESCE(SUM(points), 0) FROM points_record "
            + "WHERE user_id = #{userId} AND expired = 0 AND points > 0 "
            + "AND (expire_time IS NULL OR expire_time > #{now}) AND deleted = 0")
    long sumActivePositivePoints(@Param("userId") Long userId,
                                 @Param("now") LocalDateTime now);
}
