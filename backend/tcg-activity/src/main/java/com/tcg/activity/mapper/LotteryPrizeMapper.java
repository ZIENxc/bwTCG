package com.tcg.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.activity.entity.LotteryPrize;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 奖品Mapper接口
 * 提供奖品数据访问操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Mapper
public interface LotteryPrizeMapper extends BaseMapper<LotteryPrize> {

    /**
     * 根据活动ID查询奖品列表（含库存>0且启用的）
     *
     * @param activityId 活动ID
     * @return 奖品列表
     */
    @Select("SELECT p.*, ap.stock AS stock FROM lottery_prize p "
            + "INNER JOIN activity_prize ap ON p.id = ap.prize_id "
            + "WHERE ap.activity_id = #{activityId} "
            + "AND p.status = 1 AND ap.stock > 0 "
            + "ORDER BY p.level ASC, p.sort_order ASC, p.id ASC")
    List<LotteryPrize> selectByActivityId(@Param("activityId") Long activityId);

    /**
     * 根据活动ID查询启用的奖品列表（不限库存，用于抽奖前展示）
     *
     * @param activityId 活动ID
     * @return 奖品列表
     */
    @Select("SELECT p.*, ap.stock AS stock FROM lottery_prize p "
            + "INNER JOIN activity_prize ap ON p.id = ap.prize_id "
            + "WHERE ap.activity_id = #{activityId} "
            + "AND p.status = 1 "
            + "ORDER BY p.level ASC, p.sort_order ASC, p.id ASC")
    List<LotteryPrize> selectDisplayByActivityId(@Param("activityId") Long activityId);
}
