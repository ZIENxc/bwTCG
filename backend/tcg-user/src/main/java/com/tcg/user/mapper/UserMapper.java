package com.tcg.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.common.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 用户数据访问接口
 * 提供用户表的CRUD操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /** 锁定用户积分账户，避免积分发放、消费和过期并发覆盖。 */
    @Select("SELECT * FROM `user` WHERE id = #{userId} AND deleted = 0 FOR UPDATE")
    User selectForUpdate(@Param("userId") Long userId);

    /** 原子增加用户的累计积分和可用积分。 */
    @Update("UPDATE user SET total_points = total_points + #{points}, "
            + "available_points = available_points + #{points} "
            + "WHERE id = #{userId} AND deleted = 0")
    int incrementPoints(@Param("userId") Long userId, @Param("points") Integer points);

    /** 原子调整累计积分和可用积分，负数用于积分冲正。 */
    @Update("UPDATE user SET total_points = GREATEST(total_points + #{points}, 0), "
            + "available_points = GREATEST(available_points + #{points}, 0) "
            + "WHERE id = #{userId} AND deleted = 0")
    int adjustPoints(@Param("userId") Long userId, @Param("points") Integer points);

    /** 仅扣减可用积分，保留累计积分（用于积分到期）。 */
    @Update("UPDATE user SET available_points = GREATEST(available_points - #{points}, 0) "
            + "WHERE id = #{userId} AND deleted = 0")
    int decrementAvailablePoints(@Param("userId") Long userId, @Param("points") Integer points);
}
