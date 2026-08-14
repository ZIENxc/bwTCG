package com.tcg.activity.service;

import com.tcg.common.entity.CheckIn;

/**
 * 签到服务接口
 * 提供签到核销相关业务逻辑
 *
 * @author TCG Team
 * @version 1.0.0
 */
public interface CheckInService {

    /**
     * 扫码签到
     *
     * @param enrollmentId 报名ID
     * @param userId       用户ID
     * @param latitude     用户纬度
     * @param longitude    用户经度
     */
    void scanCheckIn(Long enrollmentId, Long userId, Double latitude, Double longitude);

    /**
     * 手动签到（商家操作）
     *
     * @param activityId 活动ID
     * @param userId     用户ID
     * @param latitude   用户纬度
     * @param longitude  用户经度
     */
    void manualCheckIn(Long activityId, Long userId, Double latitude, Double longitude);

    /**
     * 商家根据报名记录手动核销。
     *
     * @param enrollmentId 报名ID
     */
    void merchantCheckIn(Long enrollmentId);

    /**
     * 撤销商家核销，同时冲正本次签到发放的积分。
     *
     * @param enrollmentId 报名ID
     */
    void revokeCheckIn(Long enrollmentId);

    /**
     * 根据报名ID查询签到记录
     *
     * @param enrollmentId 报名ID
     * @return 签到记录
     */
    CheckIn getByEnrollmentId(Long enrollmentId);
}
