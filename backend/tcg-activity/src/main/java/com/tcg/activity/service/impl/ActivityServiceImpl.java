package com.tcg.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tcg.activity.dto.ActivityDTO;
import com.tcg.activity.mapper.ActivityMapper;
import com.tcg.activity.mapper.LotteryRecordMapper;
import com.tcg.activity.service.ActivityService;
import com.tcg.activity.service.EnrollmentService;
import com.tcg.activity.vo.ActivityVO;
import com.tcg.common.entity.Activity;
import com.tcg.common.enums.ActivityStatus;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Objects;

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
    private final LotteryRecordMapper lotteryRecordMapper;
    private final EnrollmentService enrollmentService;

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

        switch (timeRange == null ? "all" : timeRange) {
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

    @Override
    public Page<ActivityVO> pageMerchantActivities(Long merchantId, Integer page, Integer size,
                                                   Integer status, String keyword) {
        Page<Activity> source = activityMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Activity>()
                        .eq(Activity::getMerchantId, merchantId)
                        .eq(status != null, Activity::getStatus, status)
                        .like(keyword != null && !keyword.trim().isEmpty(), Activity::getTitle, keyword)
                        .orderByDesc(Activity::getStartTime));
        Page<ActivityVO> result = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        result.setRecords(source.getRecords().stream().map(this::toActivityVO).toList());
        return result;
    }

    @Override
    public ActivityVO getMerchantActivity(Long merchantId, Long activityId) {
        return toActivityVO(requireMerchantActivity(merchantId, activityId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ActivityVO createMerchantActivity(Long merchantId, ActivityDTO request) {
        validateActivity(request);
        Activity activity = toActivity(request);
        activity.setMerchantId(merchantId);
        activity.setCurrentParticipants(0);
        activity.setStatus(ActivityStatus.REGISTERING.getCode());
        activityMapper.insert(activity);
        log.info("活动创建成功: merchantId={}, activityId={}", merchantId, activity.getId());
        return toActivityVO(activity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMerchantActivity(Long merchantId, Long activityId, ActivityDTO request) {
        validateActivity(request);
        Activity existing = requireMerchantActivity(merchantId, activityId);
        if (activityMapper.selectEnrollmentCount(activityId) > 0
                && !Objects.equals(existing.getFeeCents(), request.getFeeCents())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "活动已有报名记录，不允许修改报名费");
        }
        Activity activity = toActivity(request);
        int updated = activityMapper.update(null, new LambdaUpdateWrapper<Activity>()
                .eq(Activity::getId, activityId)
                .eq(Activity::getMerchantId, merchantId)
                .set(Activity::getType, activity.getType())
                .set(Activity::getTitle, activity.getTitle())
                .set(Activity::getDescription, activity.getDescription())
                .set(Activity::getCoverImage, activity.getCoverImage())
                .set(Activity::getFormat, activity.getFormat())
                .set(Activity::getAddress, activity.getAddress())
                .set(Activity::getLatitude, activity.getLatitude())
                .set(Activity::getLongitude, activity.getLongitude())
                .set(Activity::getEnrollStartTime, activity.getEnrollStartTime())
                .set(Activity::getEnrollEndTime, activity.getEnrollEndTime())
                .set(Activity::getStartTime, activity.getStartTime())
                .set(Activity::getEndTime, activity.getEndTime())
                .set(Activity::getDrawTime, activity.getDrawTime())
                .set(Activity::getMaxParticipants, activity.getMaxParticipants())
                .set(Activity::getFeeCents, activity.getFeeCents())
                .set(Activity::getCheckInPoints, activity.getCheckInPoints())
                .set(Activity::getRequiredMatchCount, activity.getRequiredMatchCount())
                .set(Activity::getCountForLottery, activity.getCountForLottery())
                .set(Activity::getPrizeInfo, activity.getPrizeInfo()));
        if (updated != 1) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_EXIST);
        }
        log.info("活动更新成功: merchantId={}, activityId={}", merchantId, activityId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelMerchantActivity(Long merchantId, Long activityId) {
        Activity activity = requireMerchantActivity(merchantId, activityId);
        if (ActivityStatus.FINISHED.getCode().equals(activity.getStatus())) {
            throw new BusinessException("当前活动状态不允许取消");
        }
        if (!ActivityStatus.CANCELED.getCode().equals(activity.getStatus())) {
            activityMapper.update(null, new LambdaUpdateWrapper<Activity>()
                    .eq(Activity::getId, activityId)
                    .eq(Activity::getMerchantId, merchantId)
                    .set(Activity::getStatus, ActivityStatus.CANCELED.getCode()));
        }
        enrollmentService.refundAllForCanceledActivity(activityId);
        log.info("活动取消成功: merchantId={}, activityId={}", merchantId, activityId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMerchantActivity(Long merchantId, Long activityId) {
        requireMerchantActivity(merchantId, activityId);
        activityMapper.delete(new LambdaQueryWrapper<Activity>()
                .eq(Activity::getId, activityId)
                .eq(Activity::getMerchantId, merchantId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreMerchantActivity(Long merchantId, Long activityId) {
        if (activityMapper.selectDeletedMerchantActivity(merchantId, activityId) == null
                || activityMapper.restoreDeletedActivity(merchantId, activityId) != 1) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_EXIST);
        }
    }

    private Activity requireMerchantActivity(Long merchantId, Long activityId) {
        Activity activity = activityMapper.selectOne(new LambdaQueryWrapper<Activity>()
                .eq(Activity::getId, activityId)
                .eq(Activity::getMerchantId, merchantId));
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_EXIST);
        }
        return activity;
    }

    private void validateActivity(ActivityDTO request) {
        if (request == null || request.getType() == null || request.getTitle() == null
                || request.getTitle().trim().isEmpty()
                || request.getEnrollStartTime() == null || request.getEnrollEndTime() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "活动基础信息不能为空");
        }
        if (!Integer.valueOf(1).equals(request.getType())
                && !Integer.valueOf(2).equals(request.getType())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "活动类型不正确");
        }
        if (request.getFeeCents() == null || request.getFeeCents() < 0
                || (request.getMaxParticipants() != null && request.getMaxParticipants() < 0)
                || (request.getCheckInPoints() != null && request.getCheckInPoints() < 0)
                || (request.getRequiredMatchCount() != null && request.getRequiredMatchCount() < 0)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "活动数值参数不正确");
        }
        LocalDateTime enrollStart = toDateTime(request.getEnrollStartTime());
        LocalDateTime enrollEnd = toDateTime(request.getEnrollEndTime());
        if (!enrollStart.isBefore(enrollEnd)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "报名开始时间必须早于报名截止时间");
        }
        if (Integer.valueOf(1).equals(request.getType())) {
            if (request.getLocation() == null || request.getLocation().trim().isEmpty()
                    || request.getActivityStartTime() == null || request.getActivityEndTime() == null
                    || request.getLatitude() == null || request.getLongitude() == null) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "赛事活动必须填写地点、经纬度和活动时间");
            }
            if (!Double.isFinite(request.getLatitude()) || !Double.isFinite(request.getLongitude())
                    || request.getLatitude() < -90D || request.getLatitude() > 90D
                    || request.getLongitude() < -180D || request.getLongitude() > 180D) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "活动经纬度不正确");
            }
            LocalDateTime start = toDateTime(request.getActivityStartTime());
            LocalDateTime end = toDateTime(request.getActivityEndTime());
            if (enrollEnd.isAfter(start)) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "报名截止时间不能晚于活动开始时间");
            }
            if (!start.isBefore(end)) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "活动开始时间必须早于活动结束时间");
            }
        } else {
            if (request.getDrawTime() == null) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "抽选活动必须设置开奖时间");
            }
            if (enrollEnd.isAfter(toDateTime(request.getDrawTime()))) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "报名截止时间不能晚于开奖时间");
            }
        }
    }

    private Activity toActivity(ActivityDTO request) {
        Activity activity = new Activity();
        activity.setType(request.getType());
        activity.setTitle(request.getTitle().trim());
        activity.setDescription(request.getDescription());
        activity.setCoverImage(request.getCoverImage());
        activity.setFormat(request.getFormat() == null ? Integer.valueOf(1) : request.getFormat());
        activity.setAddress(Integer.valueOf(1).equals(request.getType()) ? request.getLocation().trim() : "");
        activity.setLatitude(request.getLatitude() == null
                ? Double.valueOf(0D) : request.getLatitude());
        activity.setLongitude(request.getLongitude() == null
                ? Double.valueOf(0D) : request.getLongitude());
        activity.setEnrollStartTime(toDateTime(request.getEnrollStartTime()));
        activity.setEnrollEndTime(toDateTime(request.getEnrollEndTime()));
        LocalDateTime drawTime = toDateTime(request.getDrawTime());
        activity.setStartTime(Integer.valueOf(1).equals(request.getType())
                ? toDateTime(request.getActivityStartTime()) : drawTime);
        activity.setEndTime(Integer.valueOf(1).equals(request.getType())
                ? toDateTime(request.getActivityEndTime()) : drawTime);
        activity.setDrawTime(Integer.valueOf(2).equals(request.getType()) ? drawTime : null);
        activity.setMaxParticipants(request.getMaxParticipants() == null
                ? Integer.valueOf(0) : request.getMaxParticipants());
        activity.setFeeCents(request.getFeeCents());
        activity.setCheckInPoints(Integer.valueOf(1).equals(request.getType())
                && request.getCheckInPoints() != null ? request.getCheckInPoints() : Integer.valueOf(0));
        activity.setRequiredMatchCount(request.getRequiredMatchCount() == null
                ? Integer.valueOf(0) : request.getRequiredMatchCount());
        activity.setCountForLottery(request.getCountForLottery() == null
                ? Integer.valueOf(1) : (request.getCountForLottery() ? 1 : 0));
        activity.setPrizeInfo(request.getPrizeInfo());
        return activity;
    }

    private ActivityVO toActivityVO(Activity activity) {
        ActivityVO vo = ActivityVO.from(activity);
        if (Integer.valueOf(2).equals(activity.getType())) {
            vo.setCurrentParticipants(lotteryRecordMapper.countEffectiveRegistrations(activity.getId()));
        }
        return vo;
    }

    private LocalDateTime toDateTime(Long timestamp) {
        return timestamp == null ? null
                : LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault());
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
            if (ActivityStatus.CANCELED.getCode().equals(activity.getStatus())
                    || ActivityStatus.FINISHED.getCode().equals(activity.getStatus())) {
                continue;
            }
            if (activity.getStartTime() == null || activity.getEndTime() == null) {
                log.warn("活动缺少开始或结束时间，跳过状态流转: activityId={}", activity.getId());
                continue;
            }

            Integer newStatus = null;
            if (now.isBefore(activity.getStartTime())) {
                // 活动未开始，保持报名中
                if (!ActivityStatus.REGISTERING.getCode().equals(activity.getStatus())) {
                    newStatus = ActivityStatus.REGISTERING.getCode();
                }
            } else if (now.isBefore(activity.getEndTime())) {
                // 活动进行中
                if (!ActivityStatus.ONGOING.getCode().equals(activity.getStatus())) {
                    newStatus = ActivityStatus.ONGOING.getCode();
                }
            } else {
                // 活动已结束
                if (!ActivityStatus.FINISHED.getCode().equals(activity.getStatus())) {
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
