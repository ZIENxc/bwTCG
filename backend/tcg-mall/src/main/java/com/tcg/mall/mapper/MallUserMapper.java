package com.tcg.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcg.common.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/** 商城模块读取用户基础信息。 */
@Mapper
public interface MallUserMapper extends BaseMapper<User> {

    /** 在创建订单期间锁定用户行，串行化同一账号的限购校验。 */
    @Select("SELECT * FROM `user` WHERE id = #{userId} AND deleted = 0 FOR UPDATE")
    User selectForUpdate(@Param("userId") Long userId);

    @Update("UPDATE user SET available_points = available_points - #{points} "
            + "WHERE id = #{userId} AND status = 1 AND deleted = 0 "
            + "AND available_points >= #{points}")
    int deductAvailablePoints(@Param("userId") Long userId, @Param("points") int points);

    @Update("UPDATE user SET available_points = available_points + #{points} "
            + "WHERE id = #{userId} AND deleted = 0")
    int refundAvailablePoints(@Param("userId") Long userId, @Param("points") int points);
}
