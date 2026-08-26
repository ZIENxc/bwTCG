package com.tcg.mall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tcg.common.context.UserContext;
import com.tcg.common.entity.User;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.R;
import com.tcg.common.result.ResultCode;
import com.tcg.mall.dto.OrderCreateDTO;
import com.tcg.mall.service.OrderService;
import com.tcg.common.service.WechatPayService;
import com.tcg.mall.mapper.MallUserMapper;
import com.tcg.mall.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.LinkedHashMap;

/** 小程序用户订单接口。 */
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final MallUserMapper userMapper;
    private final WechatPayService wechatPayService;

    @PostMapping("/create")
    public R<Map<String, Object>> create(@RequestBody OrderCreateDTO request) {
        if (request == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        Long userId = UserContext.getUserId();
        ensureOpenIdIfPaymentEnabled(userId);
        Long id = orderService.create(userId, request);
        return R.ok(paymentResult(userId, id));
    }

    /** 为已创建的待支付订单重新生成支付参数。 */
    @PostMapping("/pay/{id}")
    public R<Map<String, Object>> pay(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        ensureOpenIdIfPaymentEnabled(userId);
        return R.ok(paymentResult(userId, id));
    }

    @GetMapping("/list")
    public R<IPage<OrderVO>> list(@RequestParam(defaultValue = "1") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  @RequestParam(required = false) Integer status) {
        return R.ok(orderService.pageUserOrders(UserContext.getUserId(), page, size, status));
    }

    @GetMapping("/detail/{id}")
    public R<OrderVO> detail(@PathVariable Long id) {
        OrderVO order = orderService.getDetail(id);
        if (!UserContext.getUserId().equals(order.getUserId())) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }
        return R.ok(order);
    }

    @PutMapping("/cancel/{id}")
    public R<Void> cancel(@PathVariable Long id) {
        orderService.cancel(UserContext.getUserId(), id);
        return R.ok();
    }

    @PostMapping("/refund/{id}")
    public R<Void> requestRefund(@PathVariable Long id) {
        orderService.requestRefund(UserContext.getUserId(), id);
        return R.ok();
    }

    private Map<String, Object> paymentResult(Long userId, Long orderId) {
        OrderVO order = orderService.getDetail(orderId);
        if (!userId.equals(order.getUserId())) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("orderId", orderId);
        result.put("paymentStatus", order.getPayStatus());
        if (Integer.valueOf(1).equals(order.getPayStatus())) {
            return result;
        }
        if (Integer.valueOf(0).equals(order.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_CANCELED);
        }
        if (!wechatPayService.isEnabled()) {
            result.put("message", "微信支付未配置，订单暂处于待支付状态");
            return result;
        }
        User user = userMapper.selectById(userId);
        if (user == null || user.getOpenid() == null || user.getOpenid().isBlank()) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST, "用户微信身份缺失，无法支付");
        }
        final long totalCents;
        try {
            totalCents = order.getActualAmount() == null
                    ? 0L : order.getActualAmount().longValueExact();
        } catch (ArithmeticException e) {
            throw new BusinessException(ResultCode.PAYMENT_FAIL, "订单金额精度无效");
        }
        if (totalCents <= 0) {
            throw new BusinessException(ResultCode.PAYMENT_FAIL, "订单金额必须大于0");
        }
        result.put("payParams", wechatPayService.prepay(
                user.getOpenid(), order.getOrderNo(), "TCG商城订单", totalCents,
                "order:" + order.getOrderNo()));
        return result;
    }

    private void ensureOpenIdIfPaymentEnabled(Long userId) {
        if (!wechatPayService.isEnabled()) {
            return;
        }
        User user = userMapper.selectById(userId);
        if (user == null || user.getOpenid() == null || user.getOpenid().isBlank()) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST, "用户微信身份缺失，无法支付");
        }
    }
}
