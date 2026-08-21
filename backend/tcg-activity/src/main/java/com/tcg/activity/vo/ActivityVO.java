package com.tcg.activity.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.tcg.common.entity.Activity;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.ZoneId;

/** 管理端活动展示对象。 */
@Data
public class ActivityVO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private Integer type;
    private String title;
    private String description;
    private String coverImage;
    private Integer format;
    private String location;
    private Double latitude;
    private Double longitude;
    private Long enrollStartTime;
    private Long enrollEndTime;
    private Long activityStartTime;
    private Long activityEndTime;
    private Integer maxParticipants;
    private Integer currentParticipants;
    private Long feeCents;
    private Integer checkInPoints;
    private Integer requiredMatchCount;
    private Integer countForLottery;
    private String prizeInfo;
    private Integer lotteryDrawn;
    private Long drawTime;
    private Integer status;
    private Long createdAt;

    public static ActivityVO from(Activity activity) {
        ActivityVO vo = new ActivityVO();
        vo.setId(activity.getId());
        vo.setType(activity.getType());
        vo.setTitle(activity.getTitle());
        vo.setDescription(activity.getDescription());
        vo.setCoverImage(activity.getCoverImage());
        vo.setFormat(activity.getFormat());
        vo.setLocation(activity.getAddress());
        vo.setLatitude(activity.getLatitude());
        vo.setLongitude(activity.getLongitude());
        vo.setEnrollStartTime(toMillis(activity.getEnrollStartTime()));
        vo.setEnrollEndTime(toMillis(activity.getEnrollEndTime()));
        vo.setActivityStartTime(toMillis(activity.getStartTime()));
        vo.setActivityEndTime(toMillis(activity.getEndTime()));
        vo.setMaxParticipants(activity.getMaxParticipants());
        vo.setCurrentParticipants(activity.getCurrentParticipants());
        vo.setFeeCents(activity.getFeeCents());
        vo.setCheckInPoints(activity.getCheckInPoints());
        vo.setRequiredMatchCount(activity.getRequiredMatchCount());
        vo.setCountForLottery(activity.getCountForLottery());
        vo.setPrizeInfo(activity.getPrizeInfo());
        vo.setLotteryDrawn(activity.getLotteryDrawn());
        vo.setDrawTime(toMillis(activity.getDrawTime()));
        vo.setStatus(activity.getStatus());
        vo.setCreatedAt(toMillis(activity.getCreateTime()));
        return vo;
    }

    private static Long toMillis(LocalDateTime value) {
        return value == null ? null : value.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }
}
