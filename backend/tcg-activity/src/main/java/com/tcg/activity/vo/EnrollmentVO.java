package com.tcg.activity.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/** 商家签到核销页报名名单展示对象。 */
@Data
public class EnrollmentVO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long activityId;
    private String activityTitle;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;
    private String nickname;
    private String phone;
    private String checkCode;
    private Integer enrollmentStatus;
    private Integer paymentStatus;
    private Long enrolledAt;
    private Long checkedInAt;
}
