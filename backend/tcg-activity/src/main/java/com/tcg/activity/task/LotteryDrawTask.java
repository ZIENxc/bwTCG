package com.tcg.activity.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tcg.common.entity.Activity;
import com.tcg.activity.mapper.ActivityMapper;
import com.tcg.activity.service.LotteryService;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 抽奖自动开奖定时任务
 * 每分钟检查一次是否有到期未开奖的抽奖活动
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LotteryDrawTask {

    private final ActivityMapper activityMapper;
    private final LotteryService lotteryService;

    /**
     * 每分钟执行一次
     */
    @Scheduled(cron = "0 * * * * ?")
    public void autoDraw() {
        LocalDateTime now = LocalDateTime.now();
        log.debug("开始检查到期未开奖的抽奖活动...");

        // 查询 type=2(抽奖活动)、lottery_drawn=0(未开奖)、draw_time <= now(已到开奖时间)
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Activity::getType, 2)
                .eq(Activity::getLotteryDrawn, 0)
                .le(Activity::getDrawTime, now);

        List<Activity> activities = activityMapper.selectList(wrapper);

        if (activities.isEmpty()) {
            return;
        }

        log.info("发现 {} 个到期未开奖的抽奖活动", activities.size());

        for (Activity activity : activities) {
            try {
                log.info("自动开奖: activityId={}, merchantId={}", activity.getId(), activity.getMerchantId());
                lotteryService.openLottery(activity.getMerchantId(), activity.getId());
                log.info("自动开奖成功: activityId={}", activity.getId());
            } catch (BusinessException e) {
                if (ResultCode.NO_REGISTRATIONS.getCode().equals(e.getCode())) {
                    activityMapper.completeEmptyLottery(activity.getId());
                    log.info("到期抽奖无人报名，活动已正常结束: activityId={}", activity.getId());
                    continue;
                }
                log.error("自动开奖失败: activityId={}, error={}", activity.getId(), e.getMessage(), e);
            } catch (Exception e) {
                log.error("自动开奖失败: activityId={}, error={}", activity.getId(), e.getMessage(), e);
            }
        }
    }
}
