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
     * 统计用户在所有“计入抽选次数”活动中的参赛次数。
     *
     * @param userId 用户ID
     * @return 参赛次数
     */
    @Select("SELECT COUNT(DISTINCT mr.activity_id) FROM match_record mr "
            + "INNER JOIN activity a ON mr.activity_id = a.id AND a.deleted = 0 "
            + "WHERE mr.user_id = #{userId} AND mr.deleted = 0 "
            + "AND a.type = 1 AND COALESCE(a.count_for_lottery, 1) = 1")
    int countUserLotteryQualifyingCount(@Param("userId") Long userId);
}
