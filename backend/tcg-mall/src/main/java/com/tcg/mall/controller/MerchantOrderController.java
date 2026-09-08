package com.tcg.mall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.tcg.common.context.UserContext;
import com.tcg.common.entity.Order;
import com.tcg.common.enums.OrderStatus;
import com.tcg.common.enums.PayStatus;
import com.tcg.common.enums.RefundStatus;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.R;
import com.tcg.common.result.ResultCode;
import com.tcg.common.service.WechatPayService;
import com.tcg.mall.mapper.OrderMapper;
import com.tcg.mall.service.OrderService;
import com.tcg.mall.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 商家订单管理控制器
 * 提供商家对自有订单的查询、发货及退款审批操作
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/merchant/order")
@RequiredArgsConstructor
@Tag(name = "商家订单管理", description = "商家订单查询、发货及退款审批相关接口")
public class MerchantOrderController {

    private final OrderMapper orderMapper;
    private final OrderService orderService;
    private final WechatPayService wechatPayService;

    /**
     * 分页查询当前商家订单列表
     * 支持按订单状态和支付状态筛选
     *
     * @param page        当前页码
     * @param size        每页大小
     * @param orderStatus 订单状态（0-已取消，1-待付款，2-待发货，3-待收货，4-已完成）
     * @param payStatus   支付状态（0-未支付，1-已支付）
     * @return 订单分页数据
     */
    @GetMapping("/list")
    @Operation(summary = "查询商家订单列表", description = "分页查询当前商家的订单，支持订单状态和支付状态筛选")
    public R<IPage<OrderVO>> listOrders(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "订单状态") @RequestParam(required = false) Integer orderStatus,
            @Parameter(description = "兼容管理端的订单状态参数") @RequestParam(required = false) Integer status,
            @Parameter(description = "订单号") @RequestParam(required = false) String orderNo,
            @Parameter(description = "支付状态") @RequestParam(required = false) Integer payStatus) {
        Long merchantId = UserContext.getUserId();
        log.info("查询商家订单列表: merchantId={}, page={}, size={}, orderStatus={}, payStatus={}",
                merchantId, page, size, orderStatus, payStatus);

        Integer queryStatus = orderStatus != null ? orderStatus : status;
        return R.ok(orderService.pageMerchantOrders(merchantId, page, size, queryStatus, orderNo));
    }

    /**
     * 获取订单详情
     *
     * @param id 订单ID
     * @return 订单详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取订单详情", description = "根据订单ID获取订单详细信息")
    public R<OrderVO> getOrder(@Parameter(description = "订单ID") @PathVariable Long id) {
        log.info("获取订单详情: id={}", id);
        requireOwnedOrder(id);
        return R.ok(orderService.getDetail(id));
    }

    /**
     * 订单发货
     * 更新物流公司和物流单号，订单状态置为待收货(3)，记录发货时间
     *
     * @param id   订单ID
     * @param body 请求体，需包含 shippingCompany 和 trackingNo
     * @return 操作结果
     */
    @PutMapping("/{id}/ship")
    @Operation(summary = "订单发货", description = "商家填写物流信息并发货，订单状态置为待收货")
    public R<Void> shipOrder(
            @Parameter(description = "订单ID") @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        Object company = body.containsKey("shippingCompany")
                ? body.get("shippingCompany") : body.get("company");
        String shippingCompany = toStr(company);
        String trackingNo = toStr(body.get("trackingNo"));
        log.info("订单发货: id={}, shippingCompany={}, trackingNo={}", id, shippingCompany, trackingNo);

        Order order = requireOwnedOrder(id);
        if (!PayStatus.PAID.getCode().equals(order.getPayStatus())
                || !OrderStatus.UN_SHIPPED.getCode().equals(order.getOrderStatus())
                || !RefundStatus.NONE.getCode().equals(order.getRefundStatus())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "仅已付款、待发货且未申请退款的订单可以发货");
        }
        int updated = orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, id)
                .eq(Order::getMerchantId, UserContext.getUserId())
                .eq(Order::getPayStatus, PayStatus.PAID.getCode())
                .eq(Order::getOrderStatus, OrderStatus.UN_SHIPPED.getCode())
                .eq(Order::getRefundStatus, RefundStatus.NONE.getCode())
                .set(Order::getShippingCompany, shippingCompany)
                .set(Order::getTrackingNo, trackingNo)
                .set(Order::getOrderStatus, OrderStatus.SHIPPED.getCode())
                .set(Order::getShipTime, LocalDateTime.now()));
        if (updated != 1) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "订单状态已变化，请刷新后重试");
        }
        return R.ok();
    }

    /**
     * 同意退款
     * 发起微信退款并保持退款申请中状态，等待微信退款通知
     *
     * @param id 订单ID
     * @return 操作结果
     */
    @PutMapping("/{id}/refund/approve")
    @Operation(summary = "同意退款", description = "商家同意退款申请并发起微信退款")
    public R<Void> approveRefund(@Parameter(description = "订单ID") @PathVariable Long id) {
        log.info("同意退款: id={}", id);
        Order order = requireOwnedOrder(id);
        if (!PayStatus.PAID.getCode().equals(order.getPayStatus())
                || !RefundStatus.PENDING.getCode().equals(order.getRefundStatus())) {
            throw new BusinessException(ResultCode.REFUND_NOT_ALLOWED);
        }
        if (order.getPayAmount() == null || order.getPayAmount().signum() < 0) {
            throw new BusinessException(ResultCode.REFUND_FAIL, "退款金额无效");
        }
        if (order.getPayAmount().signum() == 0) {
            orderService.completeRefund(order.getId());
            return R.ok();
        }
        long amount;
        try {
            amount = order.getPayAmount().longValueExact();
        } catch (ArithmeticException e) {
            throw new BusinessException(ResultCode.REFUND_FAIL, "退款金额精度无效");
        }
        int updated = orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, order.getId())
                .eq(Order::getMerchantId, UserContext.getUserId())
                .eq(Order::getRefundStatus, RefundStatus.PENDING.getCode())
                .set(Order::getRefundStatus, RefundStatus.PROCESSING.getCode()));
        if (updated != 1) {
            throw new BusinessException(ResultCode.REFUND_PROCESSING);
        }
        try {
            wechatPayService.refund(order.getOrderNo(), order.getTransactionId(), amount,
                    "ORDREF" + order.getOrderNo(), "商城订单退款");
        } catch (RuntimeException e) {
            orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                    .eq(Order::getId, order.getId())
                    .eq(Order::getRefundStatus, RefundStatus.PROCESSING.getCode())
                    .set(Order::getRefundStatus, RefundStatus.PENDING.getCode()));
            throw e;
        }
        return R.ok();
    }

    /**
     * 拒绝退款
     * 将退款状态置为退款拒绝(3)
     *
     * @param id 订单ID
     * @return 操作结果
     */
    @PutMapping("/{id}/refund/reject")
    @Operation(summary = "拒绝退款", description = "商家拒绝退款申请，退款状态置为退款拒绝")
    public R<Void> rejectRefund(@Parameter(description = "订单ID") @PathVariable Long id) {
        log.info("拒绝退款: id={}", id);
        Order order = requireOwnedOrder(id);
        if (!RefundStatus.PENDING.getCode().equals(order.getRefundStatus())) {
            throw new BusinessException(ResultCode.REFUND_NOT_ALLOWED);
        }
        order.setRefundStatus(RefundStatus.REJECTED.getCode());
        orderMapper.updateById(order);
        return R.ok();
    }

    private Order requireOwnedOrder(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null || !UserContext.getUserId().equals(order.getMerchantId())) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }
        return order;
    }

    /**
     * 将请求体中的对象转换为String
     *
     * @param value 对象值
     * @return String值
     */
    private String toStr(Object value) {
        if (value == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        return value.toString();
    }
}
