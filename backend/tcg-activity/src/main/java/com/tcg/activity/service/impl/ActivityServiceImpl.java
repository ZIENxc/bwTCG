package com.tcg.activity.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tcg.activity.mapper.ActivityMapper;
import com.tcg.activity.service.ActivityService;
import com.tcg.common.entity.Activity;
import com.tcg.common.entity.Enrollment;
import com.tcg.common.enums.ActivityStatus;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 活动服务实现类
 * 实现活动管理业务逻辑
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {

    private final ActivityMapper activityMapper;

    /**
     * 分页查询活动列表
     *
     * @param current  当前页码
     * @param size     每页大小
     * @param status   活动状态
     * @param format   赛制
     * @param type     活动类型
     * @param activeOnly 是否仅查询未结束、未开奖的活动
     * @param timeRange 时间范围
     * @return 活动分页数据
     */
    @Override
    public IPage<Activity> pageActivities(Integer current, Integer size, Integer status,
                                          Integer format, Integer type, Boolean activeOnly, String timeRange) {
        // 根据时间范围计算时间
        String startTime = null;
        String endTime = null;
        LocalDateTime now = LocalDateTime.now();

        switch (timeRange) {
            case "week":
                startTime = now.toString().substring(0, 10);
                endTime = now.plusWeeks(1).toString().substring(0, 10);
                break;
            case "month":
                startTime = now.toString().substring(0, 10);
                endTime = now.plusMonths(1).toString().substring(0, 10);
                break;
            default:
                break;
        }

        return activityMapper.selectActivityPage(
                Page.of(current, size), status, format, type, activeOnly, startTime, endTime);
    }

    /**
     * 获取活动详情
     *
     * @param activityId 活动ID
     * @return 活动详情
     */
    @Override
    public Activity getActivityDetail(Long activityId) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_EXIST);
        }
        return activity;
    }

    /**
     * 创建活动
     *
     * @param activity 活动信息
     * @return 创建的活动
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Activity createActivity(Activity activity) {
        // 设置默认状态为报名中
        if (activity.getStatus() == null) {
            activity.setStatus(ActivityStatus.REGISTERING.getCode());
        }
        if (activity.getCurrentParticipants() == null) {
            activity.setCurrentParticipants(0);
        }

        activityMapper.insert(activity);
        log.info("活动创建成功: activityId={}", activity.getId());
        return activity;
    }

    /**
     * 更新活动
     *
     * @param activityId 活动ID
     * @param activity   活动信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateActivity(Long activityId, Activity activity) {
        Activity existing = activityMapper.selectById(activityId);
        if (existing == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_EXIST);
        }

        activity.setId(activityId);
        activityMapper.updateById(activity);
        log.info("活动更新成功: activityId={}", activityId);
    }

    /**
     * 取消活动
     *
     * @param activityId 活动ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelActivity(Long activityId) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_EXIST);
        }

        // 只有报名中和进行中的活动才能取消
        if (activity.getStatus().equals(ActivityStatus.FINISHED.getCode())
                || activity.getStatus().equals(ActivityStatus.CANCELED.getCode())) {
            throw new BusinessException("当前活动状态不允许取消");
        }

        // 更新活动状态为已取消
        Activity updateActivity = new Activity();
        updateActivity.setId(activityId);
        updateActivity.setStatus(ActivityStatus.CANCELED.getCode());
        activityMapper.updateById(updateActivity);

        log.info("活动取消成功: activityId={}", activityId);

        // 注意：实际项目中需要在这里触发自动退款逻辑
        // 此处简化处理，只记录日志
        log.info("活动取消，需要对已报名用户进行退款处理: activityId={}", activityId);
    }

    /**
     * 查询积分排行榜
     *
     * @param merchantId 商家ID
     * @param periodType 周期类型
     * @return 排行榜数据
     */
    @Override
    public List<Map<String, Object>> getPointsRanking(Long merchantId, String periodType) {
        return activityMapper.selectPointsRanking(merchantId, periodType);
    }

    /**
     * 活动状态自动流转
     * 根据时间自动更新活动状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoUpdateActivityStatus() {
        LocalDateTime now = LocalDateTime.now();

        // 查询需要更新状态的活动
        List<Activity> activities = activityMapper.selectList(null);

        for (Activity activity : activities) {
            if (activity.getStatus().equals(ActivityStatus.CANCELED.getCode())
                    || activity.getStatus().equals(ActivityStatus.FINISHED.getCode())) {
                continue;
            }

            Integer newStatus = null;
            if (now.isBefore(activity.getStartTime())) {
                // 活动未开始，保持报名中
                if (!activity.getStatus().equals(ActivityStatus.REGISTERING.getCode())) {
                    newStatus = ActivityStatus.REGISTERING.getCode();
                }
            } else if (now.isBefore(activity.getEndTime())) {
                // 活动进行中
                if (!activity.getStatus().equals(ActivityStatus.ONGOING.getCode())) {
                    newStatus = ActivityStatus.ONGOING.getCode();
                }
            } else {
                // 活动已结束
                if (!activity.getStatus().equals(ActivityStatus.FINISHED.getCode())) {
                    newStatus = ActivityStatus.FINISHED.getCode();
                }
            }

            if (newStatus != null) {
                Activity update = new Activity();
                update.setId(activity.getId());
                update.setStatus(newStatus);
                activityMapper.updateById(update);
                log.info("活动状态更新: activityId={}, newStatus={}", activity.getId(), newStatus);
            }
        }
    }
}
