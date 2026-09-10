package com.tcg.activity.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;

/** 用户签到入口中的可选活动。 */
@Data
public class CheckinActivityVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long activityId;

    private String title;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String address;

    /** 签到状态：0-未签到，1-已签到。 */
    private Integer checkinStatus;
}
