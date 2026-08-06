package com.tcg.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.common.entity.MatchRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 战绩数据访问接口
 * 提供战绩记录表的CRUD操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Mapper
public interface MatchRecordMapper extends BaseMapper<MatchRecord> {

    /**
     * 统计用户在指定活动中的总比赛场次
     * 总场次 = 胜场数 + 败场数
     *
     * @param userId     用户ID
     * @param activityId 活动ID
     * @return 总比赛场次
     */
    @Select("SELECT COALESCE(SUM(win_count + lose_count), 0) FROM match_record "
            + "WHERE user_id = #{userId} AND activity_id = #{activityId} AND deleted = 0")
    int countUserMatchCount(@Param("userId") Long userId, @Param("activityId") Long activityId);
}
