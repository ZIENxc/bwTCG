package com.tcg.activity.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tcg.activity.service.ActivityService;
import com.tcg.activity.vo.ActivityVO;
import com.tcg.common.context.UserContext;
import com.tcg.common.result.R;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MerchantActivityControllerTest {

    @AfterEach
    void clearUserContext() {
        UserContext.clear();
    }

    @Test
    void listDelegatesToUnifiedActivityService() {
        ActivityService activityService = mock(ActivityService.class);
        MerchantActivityController controller = new MerchantActivityController(activityService);
        UserContext context = new UserContext();
        context.setUserId(9L);
        UserContext.set(context);
        Page<ActivityVO> page = new Page<>(1, 10);
        when(activityService.pageMerchantActivities(9L, 1, 10, null, null)).thenReturn(page);

        R<Page<ActivityVO>> response = controller.listActivities(1, 10, null, null);

        assertSame(page, response.getData());
        verify(activityService).pageMerchantActivities(9L, 1, 10, null, null);
    }
}
