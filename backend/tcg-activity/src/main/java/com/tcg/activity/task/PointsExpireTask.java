package com.tcg.activity.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.tcg.activity.mapper.PointsRecordMapper;
import com.tcg.common.entity.PointsRecord;
import com.tcg.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** 每日凌晨处理已到期积分。 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PointsExpireTask {

    private final PointsRecordMapper pointsRecordMapper;
    private final UserMapper userMapper;

    @Scheduled(cron = "0 0 3 * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void expirePoints() {
        LocalDateTime now = LocalDateTime.now();
        int total = 0;
        while (true) {
            List<PointsRecord> records = pointsRecordMapper.selectList(new LambdaQueryWrapper<PointsRecord>()
                    .eq(PointsRecord::getExpired, 0)
                    .gt(PointsRecord::getPoints, 0)
                    .isNotNull(PointsRecord::getExpireTime)
                    .le(PointsRecord::getExpireTime, now)
                    .last("LIMIT 1000"));
            if (records.isEmpty()) {
                break;
            }

            int changed = 0;
            for (PointsRecord record : records) {
                int updated = pointsRecordMapper.update(null, new LambdaUpdateWrapper<PointsRecord>()
                        .eq(PointsRecord::getId, record.getId())
                        .eq(PointsRecord::getExpired, 0)
                        .set(PointsRecord::getExpired, 1));
                if (updated == 1 && record.getPoints() != null && record.getPoints() > 0) {
                    userMapper.decrementAvailablePoints(record.getUserId(), record.getPoints());
                    changed++;
                    total++;
                }
            }
            if (changed == 0) {
                log.warn("积分到期任务未能更新记录，停止本轮处理: batchSize={}", records.size());
                break;
            }
        }
        if (total > 0) {
            log.info("积分到期处理完成: count={}", total);
        }
    }
}
