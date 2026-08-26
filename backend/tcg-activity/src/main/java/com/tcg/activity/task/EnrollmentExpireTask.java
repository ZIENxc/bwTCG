package com.tcg.activity.task;

import com.tcg.activity.service.EnrollmentService;
import com.tcg.common.constant.CommonConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/** 定期关闭超时未支付报名并释放活动名额。 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EnrollmentExpireTask {

    private final EnrollmentService enrollmentService;

    @Scheduled(fixedDelay = 60_000L)
    public void closeExpiredEnrollments() {
        int closed = enrollmentService.closeExpiredUnpaidEnrollments(
                LocalDateTime.now().minusMinutes(CommonConstants.ENROLLMENT_PAYMENT_TIMEOUT_MINUTES));
        if (closed > 0) {
            log.info("关闭超时未支付活动报名: count={}", closed);
        }
    }
}
