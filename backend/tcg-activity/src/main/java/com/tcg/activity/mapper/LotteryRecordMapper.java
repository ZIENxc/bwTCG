package com.tcg.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tcg.activity.entity.LotteryRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 抽奖记录Mapper接口
 * 提供抽奖记录的数据访问操作
 * 支持报名记录(type=1)和中奖记录(type=2)两种类型
 *
 * @author TCG Team
 * @version 2.0.0
 */
@Mapper
public interface LotteryRecordMapper extends BaseMapper<LotteryRecord> {

    /**
     * 统计用户在指定活动和类型中的记录数
     *
     * @param userId     用户ID
     * @param activityId 活动ID
     * @param type       记录类型(1-报名,2-中奖)
     * @return 记录数
     */
    @Select("SELECT COUNT(*) FROM lottery_record WHERE user_id = #{userId} "
            + "AND activity_id = #{activityId} AND type = #{type} AND deleted = 0")
    int countByUserAndActivityAndType(@Param("userId") Long userId,
                                       @Param("activityId") Long activityId,
                                       @Param("type") Integer type);

    /** 仅在不存在有效报名记录时插入，避免并发请求重复报名。 */
    @Insert("INSERT INTO lottery_record (activity_id, user_id, type, status, enroll_time) "
            + "SELECT #{activityId}, #{userId}, 1, 0, NOW() "
            + "WHERE NOT EXISTS (SELECT 1 FROM lottery_record "
            + "WHERE user_id = #{userId} AND activity_id = #{activityId} "
            + "AND type = 1 AND deleted = 0)")
    int insertRegistrationIfAbsent(@Param("userId") Long userId,
                                   @Param("activityId") Long activityId);

    @Update("UPDATE lottery_record SET deleted = 0, enroll_time = NOW(), update_time = NOW() "
            + "WHERE user_id = #{userId} AND activity_id = #{activityId} "
            + "AND type = 1 AND status = 0 AND deleted = 1")
    int restoreCanceledRegistration(@Param("userId") Long userId,
                                     @Param("activityId") Long activityId);

    @Update("UPDATE lottery_record SET deleted = 1, update_time = NOW() "
            + "WHERE user_id = #{userId} AND activity_id = #{activityId} "
            + "AND type = 1 AND status = 0 AND deleted = 0")
    int cancelPendingRegistration(@Param("userId") Long userId,
                                   @Param("activityId") Long activityId);

    /**
     * 统计活动中指定类型的记录数
     *
     * @param activityId 活动ID
     * @param type       记录类型(1-报名,2-中奖)
     * @return 记录数
     */
    @Select("SELECT COUNT(*) FROM lottery_record WHERE activity_id = #{activityId} "
            + "AND type = #{type} AND deleted = 0")
    int countByActivityAndType(@Param("activityId") Long activityId,
                                @Param("type") Integer type);

    /**
     * 统计实际可参与开奖的用户数。
     *
     * <p>直接抽奖活动早期复用了活动报名入口，因此需要兼容 enrollment 中已生效的报名记录。
     * 赛事活动仍只统计显式报名抽奖的用户。</p>
     *
     * @param activityId 活动ID
     * @return 去重后的报名人数
     */
    @Select("SELECT COUNT(*) FROM ("
            + "SELECT user_id FROM lottery_record "
            + "WHERE activity_id = #{activityId} AND deleted = 0 "
            + "UNION "
            + "SELECT e.user_id FROM enrollment e "
            + "INNER JOIN activity a ON a.id = e.activity_id AND a.deleted = 0 "
            + "WHERE e.activity_id = #{activityId} AND a.type = 2 "
            + "AND e.payment_status = 1 AND e.enrollment_status IN (1, 2) AND e.deleted = 0"
            + ") effective_registration")
    int countEffectiveRegistrations(@Param("activityId") Long activityId);

    /**
     * 将直接抽奖活动中历史有效报名幂等同步为待开奖记录。
     *
     * @param activityId 活动ID
     * @return 新增记录数
     */
    @Insert("INSERT IGNORE INTO lottery_record "
            + "(activity_id, user_id, type, status, enroll_time) "
            + "SELECT e.activity_id, e.user_id, 1, 0, e.create_time "
            + "FROM enrollment e "
            + "INNER JOIN activity a ON a.id = e.activity_id AND a.deleted = 0 "
            + "WHERE e.activity_id = #{activityId} AND a.type = 2 "
            + "AND e.payment_status = 1 AND e.enrollment_status IN (1, 2) AND e.deleted = 0")
    int syncDirectLotteryEnrollments(@Param("activityId") Long activityId);

    /**
     * 查询活动中指定类型的记录列表
     *
     * @param activityId 活动ID
     * @param type       记录类型(1-报名,2-中奖)
     * @return 记录列表
     */
    @Select("SELECT * FROM lottery_record WHERE activity_id = #{activityId} "
            + "AND type = #{type} AND deleted = 0 "
            + "ORDER BY create_time ASC")
    List<LotteryRecord> selectByActivityAndType(@Param("activityId") Long activityId,
                                                 @Param("type") Integer type);

    /**
     * 查询用户的中奖记录
     *
     * @param userId     用户ID
     * @param activityId 活动ID
     * @return 中奖记录
     */
    @Select("SELECT * FROM lottery_record WHERE user_id = #{userId} "
            + "AND activity_id = #{activityId} AND type = 2 AND deleted = 0 "
            + "LIMIT 1")
    LotteryRecord selectWinRecordByUser(@Param("userId") Long userId,
                                        @Param("activityId") Long activityId);

    /**
     * 查询用户记录分页
     *
     * @param page       分页参数
     * @param userId     用户ID
     * @param activityId 活动ID(可为空)
     * @param type       记录类型(可为空)
     * @param status     记录状态(可为空)
     * @return 抽奖记录分页
     */
    @Select("<script>"
            + "SELECT * FROM lottery_record WHERE user_id = #{userId} AND deleted = 0"
            + "<if test='activityId != null'> AND activity_id = #{activityId}</if>"
            + "<if test='type != null'> AND type = #{type}</if>"
            + "<if test='status != null'> AND status = #{status}</if>"
            + " ORDER BY type DESC, enroll_time DESC"
            + "</script>")
    IPage<LotteryRecord> selectPageByUser(@Param("page") IPage<LotteryRecord> page,
                                           @Param("userId") Long userId,
                                           @Param("activityId") Long activityId,
                                           @Param("type") Integer type,
                                           @Param("status") Integer status);

    /**
     * 查询商家抽奖记录分页(商家端)
     * 通过活动表关联过滤当前商家的活动
     *
     * @param page       分页参数
     * @param merchantId 商家ID
     * @param activityId 活动ID(可为空)
     * @return 抽奖记录分页
     */
    @Select("<script>"
            + "SELECT r.* FROM lottery_record r "
            + "INNER JOIN activity a ON r.activity_id = a.id "
            + "WHERE a.merchant_id = #{merchantId} AND r.deleted = 0"
            + "<if test='activityId != null'> AND r.activity_id = #{activityId}</if>"
            + " ORDER BY r.type DESC, r.enroll_time DESC"
            + "</script>")
    IPage<LotteryRecord> selectPageByMerchant(@Param("page") IPage<LotteryRecord> page,
                                               @Param("merchantId") Long merchantId,
                                               @Param("activityId") Long activityId);
}
