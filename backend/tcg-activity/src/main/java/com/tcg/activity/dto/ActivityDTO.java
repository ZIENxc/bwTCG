package com.tcg.activity.dto;

import lombok.Data;

import java.math.BigDecimal;

/** 管理端活动保存参数，时间统一使用毫秒时间戳。 */
@Data
public class ActivityDTO {
    private Integer type;
    private String title;
    private String description;
    private String coverImage;
    private String location;
    private Long enrollStartTime;
    private Long enrollEndTime;
    private Long activityStartTime;
    private Long activityEndTime;
    private Long drawTime;
    private Integer maxParticipants;
    private BigDecimal fee;
    private Integer checkInPoints;
    private Integer requiredMatchCount;
}
