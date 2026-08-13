package com.tcg.activity.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tcg.common.entity.Activity;

import java.util.List;
import java.util.Map;

/**
 * 活动服务接口
 * 提供活动管理相关业务逻辑
 *
 * @author TCG Team
 * @version 1.0.0
 */
public interface ActivityService {

    /**
     * 分页查询活动列表
     *
     * @param current  当前页码
     * @param size     每页大小
     * @param status   活动状态
     * @param format   赛制
     * @param type     活动类型
     * @param activeOnly 是否仅查询未结束、未开奖的活动
     * @param timeRange 时间范围（week/month/all）
     * @return 活动分页数据
     */
    IPage<Activity> pageActivities(Integer current, Integer size, Integer status, Integer format,
                                   Integer type, Boolean activeOnly, String timeRange);

    /**
     * 获取活动详情
     *
     * @param activityId 活动ID
     * @return 活动详情
     */
    Activity getActivityDetail(Long activityId);

    /**
     * 创建活动
     *
     * @param activity 活动信息
     * @return 创建的活动
     */
    Activity createActivity(Activity activity);

    /**
     * 更新活动
     *
     * @param activityId 活动ID
     * @param activity   活动信息
     */
    void updateActivity(Long activityId, Activity activity);

    /**
     * 取消活动
     *
     * @param activityId 活动ID
     */
    void cancelActivity(Long activityId);

    /**
     * 查询积分排行榜
     *
     * @param merchantId 商家ID
     * @param periodType 周期类型
     * @return 排行榜数据
     */
    List<Map<String, Object>> getPointsRanking(Long merchantId, String periodType);

    /**
     * 活动状态自动流转
     * 根据时间自动更新活动状态
     */
    void autoUpdateActivityStatus();
}
