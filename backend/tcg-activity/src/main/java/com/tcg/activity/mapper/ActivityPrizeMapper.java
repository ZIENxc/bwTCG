package com.tcg.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.activity.entity.ActivityPrize;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 活动奖品关联Mapper接口
 * 提供活动与奖品关联的数据访问操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Mapper
public interface ActivityPrizeMapper extends BaseMapper<ActivityPrize> {

    /**
     * 新增活动奖品关联。
     * 关联表没有update_time字段，因此使用与表结构一致的专用SQL。
     *
     * @param activityId 活动ID
     * @param prizeId    奖品ID
     */
    @Insert("INSERT INTO activity_prize (activity_id, prize_id, stock, create_time, deleted) "
            + "VALUES (#{activityId}, #{prizeId}, #{stock}, NOW(), 0)")
    void insertAssociation(@Param("activityId") Long activityId,
                           @Param("prizeId") Long prizeId,
                           @Param("stock") Integer stock);

    /**
     * 原子扣减指定活动的奖品库存。
     *
     * @return 实际更新行数，0 表示库存不足
     */
    @org.apache.ibatis.annotations.Update("UPDATE activity_prize SET stock = stock - 1 "
            + "WHERE activity_id = #{activityId} AND prize_id = #{prizeId} "
            + "AND deleted = 0 AND stock > 0")
    int decrementStock(@Param("activityId") Long activityId, @Param("prizeId") Long prizeId);

    /**
     * 根据活动ID查询奖品ID列表
     *
     * @param activityId 活动ID
     * @return 奖品ID列表
     */
    @Select("SELECT prize_id FROM activity_prize WHERE activity_id = #{activityId} AND deleted = 0")
    List<Long> selectPrizeIdsByActivityId(@Param("activityId") Long activityId);

    /**
     * 根据活动ID删除所有关联
     *
     * @param activityId 活动ID
     */
    @Delete("DELETE FROM activity_prize WHERE activity_id = #{activityId}")
    void deleteByActivityId(@Param("activityId") Long activityId);
}
