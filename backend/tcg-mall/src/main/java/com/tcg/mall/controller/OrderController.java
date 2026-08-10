package com.tcg.mall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tcg.common.context.UserContext;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.R;
import com.tcg.common.result.ResultCode;
import com.tcg.mall.dto.OrderCreateDTO;
import com.tcg.mall.service.OrderService;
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

/** 小程序用户订单接口。 */
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/create")
    public R<Map<String, Long>> create(@RequestBody OrderCreateDTO request) {
        Long id = orderService.create(UserContext.getUserId(), request);
        return R.ok(Map.of("orderId", id));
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
}
