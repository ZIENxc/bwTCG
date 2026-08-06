package com.tcg.activity.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 抽奖请求DTO
 * 用于用户发起抽奖请求
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
public class LotteryDrawDTO {

    /**
     * 活动ID
     */
    @NotNull(message = "活动ID不能为空")
    private Long activityId;
}
