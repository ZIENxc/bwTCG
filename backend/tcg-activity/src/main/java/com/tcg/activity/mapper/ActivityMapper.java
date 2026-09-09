package com.tcg.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tcg.common.entity.Activity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 活动数据访问接口
 * 提供活动表的CRUD操作及自定义查询
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Mapper
public interface ActivityMapper extends BaseMapper<Activity> {

    @Select("SELECT * FROM activity WHERE id = #{activityId} AND merchant_id = #{merchantId} AND deleted = 1")
    Activity selectDeletedMerchantActivity(@Param("merchantId") Long merchantId,
                                            @Param("activityId") Long activityId);

    @Update("UPDATE activity SET deleted = 0, update_time = NOW() "
            + "WHERE id = #{activityId} AND merchant_id = #{merchantId} AND deleted = 1")
    int restoreDeletedActivity(@Param("merchantId") Long merchantId,
                               @Param("activityId") Long activityId);

    @Select("SELECT COUNT(*) FROM enrollment WHERE activity_id = #{activityId} AND deleted = 0")
    int selectEnrollmentCount(@Param("activityId") Long activityId);

    /**
     * 原子占用开奖执行权，避免定时任务和人工操作重复开奖。
     * 该更新与开奖逻辑处于同一事务，后续失败会自动回滚。
     *
     * @return 1 表示占用成功，0 表示活动已开奖
     */
    @Update("UPDATE activity SET lottery_drawn = 1, status = 3, draw_time = #{drawTime}, update_time = NOW() "
            + "WHERE id = #{activityId} AND merchant_id = #{merchantId} "
            + "AND deleted = 0 AND COALESCE(lottery_drawn, 0) = 0")
    int claimLottery(@Param("merchantId") Long merchantId,
                     @Param("activityId") Long activityId,
                     @Param("drawTime") java.time.LocalDateTime drawTime);

    /** 将到期且无人报名的抽奖正常结束，避免定时任务无限重试。 */
    @Update("UPDATE activity SET lottery_drawn = 1, status = 3, update_time = NOW() "
            + "WHERE id = #{activityId} AND COALESCE(lottery_drawn, 0) = 0")
    int completeEmptyLottery(@Param("activityId") Long activityId);

    /**
     * 分页查询活动列表（支持多条件筛选）
     *
     * @param page         分页参数
     * @param status       活动状态
     * @param format       赛制
     * @param type         活动类型
     * @param activeOnly   是否仅查询未结束、未开奖的活动
     * @param startTime    开始时间范围起始
     * @param endTime      开始时间范围结束
     * @return 活动分页数据
     */
    @Select("<script>"
            + "SELECT * FROM activity "
            + "<where>"
            + "  <if test='status != null'> AND status = #{status}</if>"
            + "  <if test='format != null'> AND format = #{format}</if>"
            + "  <if test='type != null'> AND type = #{type}</if>"
            + "  <if test='activeOnly != null and activeOnly'>"
            + "    AND COALESCE(draw_time, end_time) &gt; NOW()"
            + "    AND COALESCE(lottery_drawn, 0) = 0"
            + "    AND status IN (1, 2)"
            + "  </if>"
            + "  <if test='startTime != null'> AND start_time >= #{startTime}</if>"
            + "  <if test='endTime != null'> AND start_time &lt;= #{endTime}</if>"
            + "  AND deleted = 0"
            + "</where>"
            + " ORDER BY start_time DESC"
            + "</script>")
    IPage<Activity> selectActivityPage(Page<Activity> page,
                                       @Param("status") Integer status,
                                       @Param("format") Integer format,
                                       @Param("type") Integer type,
                                       @Param("activeOnly") Boolean activeOnly,
                                       @Param("startTime") String startTime,
                                       @Param("endTime") String endTime);

    /**
     * 查询积分排行榜
     *
     * @param merchantId 商家ID
     * @param periodType 周期类型（week/month/year）
     * @return 排行榜数据
     */
    @Select("<script>"
            + "SELECT u.id AS userId, u.nickname, u.avatar_url AS avatarUrl, "
            + "SUM(pr.points) AS totalPoints, COUNT(DISTINCT pr.source_id) AS activityCount "
            + "FROM points_record pr "
            + "INNER JOIN user u ON pr.user_id = u.id "
            + "WHERE pr.deleted = 0 "
            + "AND u.deleted = 0 "
            + "AND pr.points > 0 "
            + "<if test='merchantId != null'>"
            + "  AND pr.source_id IN (SELECT id FROM activity WHERE merchant_id = #{merchantId})"
            + "</if>"
            + "<if test='periodType == \"week\"'>"
            + "  AND pr.create_time >= DATE_SUB(NOW(), INTERVAL WEEKDAY(NOW()) - 1 DAY)"
            + "</if>"
            + "<if test='periodType == \"month\"'>"
            + "  AND MONTH(pr.create_time) = MONTH(NOW()) AND YEAR(pr.create_time) = YEAR(NOW())"
            + "</if>"
            + "<if test='periodType == \"year\"'>"
            + "  AND YEAR(pr.create_time) = YEAR(NOW())"
            + "</if>"
            + "GROUP BY pr.user_id "
            + "ORDER BY totalPoints DESC "
            + "LIMIT 100"
            + "</script>")
    List<Map<String, Object>> selectPointsRanking(@Param("merchantId") Long merchantId,
                                                  @Param("periodType") String periodType);
}
