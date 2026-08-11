package com.tcg.activity.service.impl;

import com.tcg.activity.entity.LotteryPrize;
import com.tcg.activity.mapper.ActivityPrizeMapper;
import com.tcg.activity.mapper.LotteryRecordMapper;
import com.tcg.activity.mapper.MatchRecordMapper;
import com.tcg.activity.mapper.LotteryPrizeMapper;
import com.tcg.activity.service.ActivityService;
import com.tcg.activity.service.EnrollmentService;
import com.tcg.activity.vo.LotteryEligibilityVO;
import com.tcg.activity.vo.PrizeVO;
import com.tcg.common.entity.Activity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LotteryServiceImplTest {

    private final LotteryServiceImpl lotteryService = new LotteryServiceImpl(
            null, null, null, null, null, null, null, null, null);

    @Test
    void selectPrizeReturnsPrizeWhenTicketFallsWithinRate() {
        LotteryPrize firstPrize = prize(10, "0.1000");
        LotteryPrize secondPrize = prize(10, "0.2000");
        Random random = randomReturning(0.15);

        LotteryPrize result = lotteryService.selectPrize(List.of(firstPrize, secondPrize), random);

        assertEquals(secondPrize, result);
    }

    @Test
    void selectPrizeSkipsPrizeWithoutStock() {
        LotteryPrize unavailablePrize = prize(0, "0.8000");
        LotteryPrize availablePrize = prize(1, "0.2000");
        Random random = randomReturning(0.15);

        LotteryPrize result = lotteryService.selectPrize(List.of(unavailablePrize, availablePrize), random);

        assertEquals(availablePrize, result);
    }

    @Test
    void selectPrizeReturnsNullForUncoveredProbability() {
        Random random = randomReturning(0.75);

        LotteryPrize result = lotteryService.selectPrize(List.of(prize(1, "0.3000")), random);

        assertNull(result);
    }

    @Test
    void getPrizeByIdIncludesEnabledStatus() {
        LotteryPrizeMapper prizeMapper = mock(LotteryPrizeMapper.class);
        LotteryServiceImpl service = new LotteryServiceImpl(
                prizeMapper, null, null, null, null, null, null, null, null);
        LotteryPrize prize = prize(1, "0.3000");
        prize.setId(1L);
        prize.setMerchantId(9L);
        prize.setStatus(1);
        when(prizeMapper.selectById(1L)).thenReturn(prize);

        PrizeVO result = service.getPrizeById(9L, 1L);

        assertEquals(1, result.getStatus());
    }

    @Test
    void configActivityPrizesUsesAssociationTableInsert() {
        LotteryPrizeMapper prizeMapper = mock(LotteryPrizeMapper.class);
        ActivityPrizeMapper activityPrizeMapper = mock(ActivityPrizeMapper.class);
        ActivityService activityService = mock(ActivityService.class);
        LotteryServiceImpl service = new LotteryServiceImpl(
                prizeMapper, null, activityPrizeMapper, null, activityService, null, null, null, null);

        Activity activity = new Activity();
        activity.setId(11L);
        activity.setMerchantId(9L);
        activity.setType(2);
        activity.setLotteryDrawn(0);
        LotteryPrize prize = prize(5, "0.3000");
        prize.setId(22L);
        prize.setMerchantId(9L);
        when(activityService.getActivityDetail(11L)).thenReturn(activity);
        when(prizeMapper.selectById(22L)).thenReturn(prize);

        service.configActivityPrizes(9L, 11L, List.of(22L));

        verify(activityPrizeMapper).deleteByActivityId(11L);
        verify(activityPrizeMapper).insertAssociation(11L, 22L, 5);
    }

    @Test
    void directLotteryIsEligibleWithoutActivityEnrollment() {
        LotteryRecordMapper recordMapper = mock(LotteryRecordMapper.class);
        MatchRecordMapper matchRecordMapper = mock(MatchRecordMapper.class);
        ActivityService activityService = mock(ActivityService.class);
        EnrollmentService enrollmentService = mock(EnrollmentService.class);
        LotteryServiceImpl service = new LotteryServiceImpl(
                null, recordMapper, null, matchRecordMapper,
                activityService, enrollmentService, null, null, null);
        Activity activity = new Activity();
        activity.setType(2);
        activity.setRequiredMatchCount(0);
        activity.setLotteryDrawn(0);
        when(activityService.getActivityDetail(11L)).thenReturn(activity);
        when(recordMapper.countByUserAndActivityAndType(7L, 11L, 1)).thenReturn(0);

        LotteryEligibilityVO result = service.getEligibility(7L, 11L);

        assertEquals(true, result.getEnrolled());
        assertEquals(true, result.getEligible());
        verify(enrollmentService, org.mockito.Mockito.never()).getByUserAndActivity(7L, 11L);
    }

    @Test
    void countRegistrationsIncludesEffectiveLegacyEnrollments() {
        LotteryRecordMapper recordMapper = mock(LotteryRecordMapper.class);
        LotteryServiceImpl service = new LotteryServiceImpl(
                null, recordMapper, null, null, null, null, null, null, null);
        when(recordMapper.countEffectiveRegistrations(11L)).thenReturn(1);

        int result = service.countRegistrations(11L);

        assertEquals(1, result);
        verify(recordMapper).countEffectiveRegistrations(11L);
    }

    private LotteryPrize prize(int stock, String winRate) {
        LotteryPrize prize = new LotteryPrize();
        prize.setStock(stock);
        prize.setWinRate(new BigDecimal(winRate));
        return prize;
    }

    private Random randomReturning(double ticket) {
        Random random = mock(Random.class);
        when(random.nextDouble()).thenReturn(ticket);
        return random;
    }
}
