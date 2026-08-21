package com.tcg.activity.dto;

import lombok.Data;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 管理端活动保存参数，时间统一使用毫秒时间戳。 */
@Data
public class ActivityDTO {
    @NotNull(message = "活动类型不能为空")
    @Min(value = 1, message = "活动类型不正确")
    @Max(value = 2, message = "活动类型不正确")
    private Integer type;
    @NotBlank(message = "活动标题不能为空")
    @Size(max = 50, message = "活动标题不能超过50个字符")
    private String title;
    private String description;
    private String coverImage;
    @Min(value = 1, message = "赛制不正确")
    @Max(value = 3, message = "赛制不正确")
    private Integer format;
    private String location;
    @Min(value = -90, message = "纬度不正确")
    @Max(value = 90, message = "纬度不正确")
    private Double latitude;
    @Min(value = -180, message = "经度不正确")
    @Max(value = 180, message = "经度不正确")
    private Double longitude;
    @NotNull(message = "报名开始时间不能为空")
    private Long enrollStartTime;
    @NotNull(message = "报名截止时间不能为空")
    private Long enrollEndTime;
    private Long activityStartTime;
    private Long activityEndTime;
    private Long drawTime;
    @Min(value = 0, message = "人数上限不能小于0")
    @Max(value = 9999, message = "人数上限不能超过9999")
    private Integer maxParticipants;
    @NotNull(message = "报名费用不能为空")
    @Min(value = 0, message = "报名费用不能小于0")
    @Max(value = 100000000, message = "报名费用不能超过100万元")
    private Long feeCents;
    @Min(value = 0, message = "签到积分不能小于0")
    @Max(value = 100000, message = "签到积分不能超过100000")
    private Integer checkInPoints;
    @Min(value = 0, message = "最低比赛场次不能小于0")
    @Max(value = 999, message = "最低比赛场次不能超过999")
    private Integer requiredMatchCount;
    private Boolean countForLottery;
    private String prizeInfo;
}
