package com.tcg.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tcg.activity.mapper.ActivityMapper;
import com.tcg.activity.mapper.CheckInMapper;
import com.tcg.activity.mapper.EnrollmentMapper;
import com.tcg.common.context.UserContext;
import com.tcg.common.entity.Activity;
import com.tcg.common.entity.CheckIn;
import com.tcg.common.entity.Enrollment;
import com.tcg.common.entity.Order;
import com.tcg.common.entity.Product;
import com.tcg.common.enums.OrderStatus;
import com.tcg.common.enums.PayStatus;
import com.tcg.common.enums.RefundStatus;
import com.tcg.common.result.R;
import com.tcg.common.vo.DashboardStatsVO;
import com.tcg.common.vo.TrendItemVO;
import com.tcg.mall.mapper.OrderMapper;
import com.tcg.mall.mapper.ProductMapper;
import com.tcg.user.mapper.UserMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商家仪表盘控制器
 * 提供商家后台首页所需的各项业务统计数据及趋势数据
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/merchant/dashboard")
@RequiredArgsConstructor
@Tag(name = "商家仪表盘", description = "商家后台仪表盘数据统计接口")
public class DashboardController {

    /**
     * 趋势统计天数（含今天）
     */
    private static final int TREND_DAYS = 7;

    /**
     * 日期格式化器
     */
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final ActivityMapper activityMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final CheckInMapper checkInMapper;
    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;

    /**
     * 获取仪表盘统计数据
     * 统计当前商家的各项业务指标，包括今日报名、待发货订单、近7天活动、
     * 今日销售额、商品总数、会员总数、退款中订单、近7天签到
     *
     * @return 仪表盘统计数据
     */
    @GetMapping("/stats")
    @Operation(summary = "获取仪表盘统计数据", description = "统计当前商家的各项业务指标")
    public R<DashboardStatsVO> getStats() {
        Long merchantId = UserContext.getUserId();
        log.info("获取仪表盘统计数据: merchantId={}", merchantId);

        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime weekStart = today.minusDays(TREND_DAYS - 1L).atStartOfDay();

        List<Long> activityIds = listMerchantActivityIds(merchantId);

        DashboardStatsVO stats = new DashboardStatsVO();
        stats.setTodayEnrollments(countTodayEnrollments(activityIds, todayStart));
        stats.setPendingShipOrders(orderMapper.selectCount(new QueryWrapper<Order>()
                .eq("merchant_id", merchantId)
                .eq("order_status", OrderStatus.UN_SHIPPED.getCode())));
        stats.setWeekActivities(activityMapper.selectCount(new QueryWrapper<Activity>()
                .eq("merchant_id", merchantId)
                .ge("create_time", weekStart)));
        stats.setTodaySales(sumTodaySales(merchantId, todayStart));
        stats.setTotalProducts(productMapper.selectCount(new QueryWrapper<Product>()
                .eq("merchant_id", merchantId)));
        stats.setTotalMembers(userMapper.selectCount(new QueryWrapper<>()));
        stats.setRefundingOrders(orderMapper.selectCount(new QueryWrapper<Order>()
                .eq("merchant_id", merchantId)
                .in("refund_status", RefundStatus.PENDING.getCode(),
                        RefundStatus.PROCESSING.getCode())));
        stats.setWeekCheckins(countWeekCheckins(activityIds, weekStart));

        return R.ok(stats);
    }

    /**
     * 获取报名趋势
     * 返回最近7天每天的新增报名数量，无数据日期补0
     *
     * @return 报名趋势数据列表
     */
    @GetMapping("/enrollment-trend")
    @Operation(summary = "获取报名趋势", description = "获取最近7天的报名数量趋势")
    public R<List<TrendItemVO>> getEnrollmentTrend() {
        Long merchantId = UserContext.getUserId();
        log.info("获取报名趋势: merchantId={}", merchantId);

        LocalDate today = LocalDate.now();
        LocalDateTime weekStart = today.minusDays(TREND_DAYS - 1L).atStartOfDay();
        List<Long> activityIds = listMerchantActivityIds(merchantId);

        Map<String, BigDecimal> dataMap = new LinkedHashMap<>();
        if (!activityIds.isEmpty()) {
            List<Map<String, Object>> rows = enrollmentMapper.selectMaps(new QueryWrapper<Enrollment>()
                    .select("DATE(create_time) AS statDate, COUNT(*) AS statValue")
                    .in("activity_id", activityIds)
                    .ge("create_time", weekStart)
                    .groupBy("DATE(create_time)")
                    .orderByAsc("DATE(create_time)"));
            for (Map<String, Object> row : rows) {
                dataMap.put(toDateStr(row.get("statDate")), toBigDecimal(row.get("statValue")));
            }
        }
        return R.ok(fillTrend(today, dataMap));
    }

    /**
     * 获取销售趋势
     * 返回最近7天每天的已支付订单实付金额合计，无数据日期补0
     *
     * @return 销售趋势数据列表
     */
    @GetMapping("/sales-trend")
    @Operation(summary = "获取销售趋势", description = "获取最近7天的销售额趋势")
    public R<List<TrendItemVO>> getSalesTrend() {
        Long merchantId = UserContext.getUserId();
        log.info("获取销售趋势: merchantId={}", merchantId);

        LocalDate today = LocalDate.now();
        LocalDateTime weekStart = today.minusDays(TREND_DAYS - 1L).atStartOfDay();

        List<Map<String, Object>> rows = orderMapper.selectMaps(new QueryWrapper<Order>()
                .select("DATE(create_time) AS statDate, IFNULL(SUM(pay_amount),0) AS statValue")
                .eq("merchant_id", merchantId)
                .eq("pay_status", PayStatus.PAID.getCode())
                .ge("create_time", weekStart)
                .groupBy("DATE(create_time)")
                .orderByAsc("DATE(create_time)"));
        Map<String, BigDecimal> dataMap = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            dataMap.put(toDateStr(row.get("statDate")), toBigDecimal(row.get("statValue")));
        }
        return R.ok(fillTrend(today, dataMap));
    }

    /**
     * 查询当前商家名下的活动ID列表
     *
     * @param merchantId 商家ID
     * @return 活动ID列表，无活动时返回空列表
     */
    private List<Long> listMerchantActivityIds(Long merchantId) {
        return activityMapper.selectList(new QueryWrapper<Activity>()
                        .select("id")
                        .eq("merchant_id", merchantId))
                .stream()
                .map(Activity::getId)
                .collect(Collectors.toList());
    }

    /**
     * 统计今日报名数（当前商家活动）
     *
     * @param activityIds 商家活动ID列表
     * @param todayStart  今日起始时间
     * @return 今日报名数
     */
    private Long countTodayEnrollments(List<Long> activityIds, LocalDateTime todayStart) {
        if (activityIds.isEmpty()) {
            return 0L;
        }
        return enrollmentMapper.selectCount(new QueryWrapper<Enrollment>()
                .in("activity_id", activityIds)
                .ge("create_time", todayStart));
    }

    /**
     * 统计近7天签到数（当前商家活动）
     *
     * @param activityIds 商家活动ID列表
     * @param weekStart   近7天起始时间
     * @return 近7天签到数
     */
    private Long countWeekCheckins(List<Long> activityIds, LocalDateTime weekStart) {
        if (activityIds.isEmpty()) {
            return 0L;
        }
        return checkInMapper.selectCount(new QueryWrapper<CheckIn>()
                .in("activity_id", activityIds)
                .ge("create_time", weekStart));
    }

    /**
     * 统计今日销售额（已支付订单实付金额合计）
     *
     * @param merchantId 商家ID
     * @param todayStart  今日起始时间
     * @return 今日销售额，无数据返回0
     */
    private BigDecimal sumTodaySales(Long merchantId, LocalDateTime todayStart) {
        List<Map<String, Object>> rows = orderMapper.selectMaps(new QueryWrapper<Order>()
                .select("IFNULL(SUM(pay_amount),0) AS total")
                .eq("merchant_id", merchantId)
                .eq("pay_status", PayStatus.PAID.getCode())
                .ge("create_time", todayStart));
        if (rows == null || rows.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return toBigDecimal(rows.get(0).get("total"));
    }

    /**
     * 按日期补全趋势数据，缺失日期补0，按日期升序返回
     *
     * @param today   今日日期
     * @param dataMap 已有数据映射（日期字符串 -> 数值）
     * @return 补全后的趋势数据列表
     */
    private List<TrendItemVO> fillTrend(LocalDate today, Map<String, BigDecimal> dataMap) {
        List<TrendItemVO> result = new ArrayList<>(TREND_DAYS);
        for (int i = TREND_DAYS - 1; i >= 0; i--) {
            String dateStr = today.minusDays(i).format(DATE_FORMATTER);
            TrendItemVO item = new TrendItemVO();
            item.setDate(dateStr);
            item.setValue(dataMap.getOrDefault(dateStr, BigDecimal.ZERO));
            result.add(item);
        }
        return result;
    }

    /**
     * 将数据库返回的日期对象转换为yyyy-MM-dd字符串
     *
     * @param obj 日期对象
     * @return 日期字符串
     */
    private String toDateStr(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof LocalDate) {
            return ((LocalDate) obj).format(DATE_FORMATTER);
        }
        if (obj instanceof java.sql.Date) {
            return ((java.sql.Date) obj).toLocalDate().format(DATE_FORMATTER);
        }
        if (obj instanceof java.util.Date) {
            return new java.text.SimpleDateFormat("yyyy-MM-dd").format((java.util.Date) obj);
        }
        return obj.toString();
    }

    /**
     * 将数据库返回的数值对象转换为BigDecimal，空值返回0
     *
     * @param obj 数值对象
     * @return BigDecimal数值
     */
    private BigDecimal toBigDecimal(Object obj) {
        if (obj == null) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(obj.toString());
    }
}
