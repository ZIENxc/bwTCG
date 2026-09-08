package com.tcg.activity.task;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PointsExpireTaskTest {

    @Test
    void shouldOnlyExpireUnconsumedPointsFromDueBatch() {
        assertEquals(20, PointsExpireTask.calculateExpiringDeduction(70, 50, 100));
    }

    @Test
    void shouldNotDeductFreshPointsWhenDueBatchWasFullyConsumed() {
        assertEquals(0, PointsExpireTask.calculateExpiringDeduction(30, 50, 100));
    }

    @Test
    void shouldLimitDeductionToDueBatch() {
        assertEquals(100, PointsExpireTask.calculateExpiringDeduction(500, 200, 100));
    }
}
