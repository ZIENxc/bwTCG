package com.tcg.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tcg.common.entity.CartItem;
import com.tcg.common.entity.Order;
import com.tcg.common.entity.OrderItem;
import com.tcg.common.entity.Product;
import com.tcg.common.entity.ProductSpec;
import com.tcg.common.entity.User;
import com.tcg.common.entity.UserAddress;
import com.tcg.common.enums.OrderStatus;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.messaging.DomainEvent;
import com.tcg.common.messaging.DomainEventPublisher;
import com.tcg.common.messaging.DomainEventTypes;
import com.tcg.common.result.ResultCode;
import com.tcg.mall.dto.OrderCreateDTO;
import com.tcg.mall.mapper.CartItemMapper;
import com.tcg.mall.mapper.MallUserAddressMapper;
import com.tcg.mall.mapper.MallUserMapper;
import com.tcg.mall.mapper.OrderItemMapper;
import com.tcg.mall.mapper.OrderMapper;
import com.tcg.mall.mapper.ProductMapper;
import com.tcg.mall.mapper.ProductSpecMapper;
import com.tcg.mall.service.OrderService;
import com.tcg.mall.vo.OrderItemVO;
import com.tcg.mall.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/** 订单业务实现。 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final BigDecimal EXPRESS_FREIGHT = new BigDecimal("800");

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;
    private final ProductSpecMapper productSpecMapper;
    private final CartItemMapper cartItemMapper;
    private final MallUserAddressMapper addressMapper;
    private final MallUserMapper userMapper;
    private final DomainEventPublisher eventPublisher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(Long userId, OrderCreateDTO request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "订单商品不能为空");
        }
        int shippingType = request.getShippingType() == null ? 1 : request.getShippingType();
        if (shippingType != 1 && shippingType != 2) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "配送方式不正确");
        }

        UserAddress address = requireAddress(userId, request.getAddressId(), shippingType);
        List<OrderItem> orderItems = new ArrayList<>();
        Long merchantId = null;
        BigDecimal goodsAmount = BigDecimal.ZERO;
        Map<Long, Integer> requestedQuantities = new HashMap<>();
        for (OrderCreateDTO.Item requestItem : request.getItems()) {
            Product product = requireProduct(requestItem.getProductId());
            requestedQuantities.merge(product.getId(),
                    requireQuantity(requestItem.getQuantity()), Integer::sum);
        }
        for (OrderCreateDTO.Item requestItem : request.getItems()) {
            int quantity = requireQuantity(requestItem.getQuantity());
            Product product = requireProduct(requestItem.getProductId());
            if (merchantId == null) {
                merchantId = product.getMerchantId();
            } else if (!merchantId.equals(product.getMerchantId())) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "一次只能结算同一商家的商品");
            }
            requireShippingSupport(shippingType, product);
            requirePurchaseLimit(userId, product,
                    requestedQuantities.getOrDefault(product.getId(), quantity));

            ProductSpec spec = requireSpec(product, requestItem.getSpecId());
            BigDecimal price = spec == null ? product.getBasePrice() : spec.getPrice();
            int updated = spec == null
                    ? productMapper.decrementStock(product.getId(), quantity)
                    : productSpecMapper.decrementStock(spec.getId(), quantity);
            if (updated == 0) {
                throw new BusinessException(ResultCode.PRODUCT_STOCK_INSUFFICIENT);
            }
            if (spec != null && productMapper.decrementStock(product.getId(), quantity) == 0) {
                throw new BusinessException(ResultCode.PRODUCT_STOCK_INSUFFICIENT);
            }

            OrderItem item = buildItem(product, spec, price, quantity);
            goodsAmount = goodsAmount.add(item.getSubtotal());
            orderItems.add(item);
        }

        BigDecimal freight = shippingType == 1 ? EXPRESS_FREIGHT : BigDecimal.ZERO;
        Order order = buildOrder(userId, merchantId, goodsAmount.add(freight),
                shippingType, address, request.getRemark());
        orderMapper.insert(order);

        for (int index = 0; index < orderItems.size(); index++) {
            OrderItem item = orderItems.get(index);
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
            removeCartItem(userId, request.getItems().get(index).getCartId());
        }
        eventPublisher.publish(DomainEvent.create(DomainEventTypes.ORDER_CREATED, "order",
                order.getId(), Map.of(
                        "orderId", order.getId(),
                        "orderNo", order.getOrderNo(),
                        "userId", userId,
                        "merchantId", merchantId,
                        "totalAmount", order.getTotalAmount())));
        return order.getId();
    }

    @Override
    public IPage<OrderVO> pageUserOrders(Long userId, int page, int size, Integer status) {
        return pageOrders(new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(status != null, Order::getOrderStatus, status)
                .orderByDesc(Order::getCreateTime), page, size);
    }

    @Override
    public IPage<OrderVO> pageMerchantOrders(Long merchantId, int page, int size,
                                             Integer status, String orderNo) {
        return pageOrders(new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId)
                .eq(status != null, Order::getOrderStatus, status)
                .like(orderNo != null && !orderNo.isBlank(), Order::getOrderNo, orderNo)
                .orderByDesc(Order::getCreateTime), page, size);
    }

    @Override
    public OrderVO getDetail(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }
        return convert(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !userId.equals(order.getUserId())) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }
        if (!OrderStatus.UNPAID.getCode().equals(order.getOrderStatus())) {
            throw new BusinessException(ResultCode.ORDER_PAID, "只有待付款订单可以取消");
        }
        order.setOrderStatus(OrderStatus.CANCELED.getCode());
        orderMapper.updateById(order);
        for (OrderItem item : listItems(orderId)) {
            productMapper.incrementStock(item.getProductId(), item.getQuantity());
            if (item.getSpecId() != null) {
                productSpecMapper.incrementStock(item.getSpecId(), item.getQuantity());
            }
        }
        eventPublisher.publish(DomainEvent.create(DomainEventTypes.ORDER_CANCELED, "order",
                orderId, Map.of("orderId", orderId, "userId", userId)));
    }

    private IPage<OrderVO> pageOrders(LambdaQueryWrapper<Order> wrapper, int page, int size) {
        IPage<Order> source = orderMapper.selectPage(Page.of(page, size), wrapper);
        Page<OrderVO> result = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        result.setRecords(source.getRecords().stream().map(this::convert).toList());
        return result;
    }

    private OrderVO convert(Order order) {
        List<OrderItem> items = listItems(order.getId());
        BigDecimal goodsAmount = items.stream().map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal freight = order.getTotalAmount().subtract(goodsAmount).max(BigDecimal.ZERO);
        User user = userMapper.selectById(order.getUserId());

        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setUserId(order.getUserId());
        vo.setNickname(user == null ? null : user.getNickname());
        vo.setItems(items.stream().map(this::convertItem).toList());
        vo.setTotalCount(items.stream().mapToInt(OrderItem::getQuantity).sum());
        vo.setGoodsAmount(goodsAmount);
        vo.setFreightAmount(freight);
        vo.setTotalAmount(order.getTotalAmount());
        vo.setActualAmount(order.getPayAmount());
        vo.setStatus(order.getOrderStatus());
        vo.setPayStatus(order.getPayStatus());
        vo.setRefundStatus(order.getRefundStatus());
        vo.setShippingType(order.getShippingType());
        vo.setReceiver(order.getReceiverName());
        vo.setPhone(order.getReceiverPhone());
        vo.setAddressText(order.getReceiverAddress());
        vo.setAddress(addressMap(order));
        vo.setShippingCompany(order.getShippingCompany());
        vo.setTrackingNo(order.getTrackingNo());
        vo.setRemark(order.getRemark());
        vo.setCreateTime(order.getCreateTime());
        vo.setCreatedAt(order.getCreateTime());
        vo.setPayTime(order.getPayTime());
        vo.setPaidAt(order.getPayTime());
        vo.setShipTime(order.getShipTime());
        vo.setShippedAt(order.getShipTime());
        return vo;
    }

    private OrderItemVO convertItem(OrderItem item) {
        OrderItemVO vo = new OrderItemVO();
        vo.setProductId(item.getProductId());
        vo.setSpecId(item.getSpecId());
        vo.setProductName(item.getProductName());
        vo.setName(item.getProductName());
        vo.setCoverImage(item.getProductImage());
        vo.setCoverUrl(item.getProductImage());
        vo.setSpec(item.getSpecName());
        vo.setSpecText(item.getSpecName());
        vo.setPrice(item.getPrice());
        vo.setQuantity(item.getQuantity());
        vo.setSubtotal(item.getSubtotal());
        return vo;
    }

    private Order buildOrder(Long userId, Long merchantId, BigDecimal total,
                             int shippingType, UserAddress address, String remark) {
        Order order = new Order();
        order.setOrderNo("ORD" + System.currentTimeMillis()
                + UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT));
        order.setUserId(userId);
        order.setMerchantId(merchantId);
        order.setTotalAmount(total);
        order.setPayAmount(total);
        order.setPayStatus(0);
        order.setOrderStatus(OrderStatus.UNPAID.getCode());
        order.setRefundStatus(0);
        order.setShippingType(shippingType);
        order.setRemark(remark);
        if (address != null) {
            order.setReceiverName(address.getReceiverName());
            order.setReceiverPhone(address.getReceiverPhone());
            order.setReceiverAddress(String.join("", address.getProvince(), address.getCity(),
                    address.getDistrict(), address.getDetailAddress()));
        }
        return order;
    }

    private OrderItem buildItem(Product product, ProductSpec spec, BigDecimal price, int quantity) {
        OrderItem item = new OrderItem();
        item.setProductId(product.getId());
        item.setSpecId(spec == null ? null : spec.getId());
        item.setSpecName(spec == null ? null : spec.getSpecName());
        item.setProductName(product.getName());
        item.setProductImage(product.getCoverImage());
        item.setPrice(price);
        item.setQuantity(quantity);
        item.setSubtotal(price.multiply(BigDecimal.valueOf(quantity)));
        return item;
    }

    private Product requireProduct(Long productId) {
        Product product = productId == null ? null : productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_EXIST);
        }
        if (!Integer.valueOf(1).equals(product.getStatus())) {
            throw new BusinessException(ResultCode.PRODUCT_OFF_SHELF);
        }
        return product;
    }

    private void requireShippingSupport(int shippingType, Product product) {
        if (shippingType == 1 && !Integer.valueOf(1).equals(product.getSupportExpress())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "该商品不支持快递配送");
        }
        if (shippingType == 2 && !Integer.valueOf(1).equals(product.getSupportPickup())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "该商品不支持到店自提");
        }
    }

    private void requirePurchaseLimit(Long userId, Product product, int requestedQuantity) {
        int limit = product.getPurchaseLimit() == null ? 0 : product.getPurchaseLimit();
        if (limit <= 0) {
            return;
        }
        List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .ne(Order::getOrderStatus, OrderStatus.CANCELED.getCode()));
        List<Long> orderIds = orders.stream().map(Order::getId).collect(Collectors.toList());
        int purchased = 0;
        if (!orderIds.isEmpty()) {
            purchased = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                            .eq(OrderItem::getProductId, product.getId())
                            .in(OrderItem::getOrderId, orderIds))
                    .stream().mapToInt(OrderItem::getQuantity).sum();
        }
        if (purchased + requestedQuantity > limit) {
            throw new BusinessException(ResultCode.PRODUCT_PURCHASE_LIMIT,
                    "该商品每个账号最多购买" + limit + "件");
        }
    }

    private ProductSpec requireSpec(Product product, Long specId) {
        if (specId == null && !Integer.valueOf(1).equals(product.getIsMultiSpec())) {
            return null;
        }
        ProductSpec spec = specId == null ? null : productSpecMapper.selectById(specId);
        if (spec == null || !product.getId().equals(spec.getProductId())) {
            throw new BusinessException(ResultCode.PRODUCT_SPEC_NOT_EXIST);
        }
        return spec;
    }

    private UserAddress requireAddress(Long userId, Long addressId, int shippingType) {
        if (shippingType == 2) {
            return null;
        }
        UserAddress address = addressId == null ? null : addressMapper.selectById(addressId);
        if (address == null || !userId.equals(address.getUserId())) {
            throw new BusinessException(ResultCode.ADDRESS_NOT_EXIST);
        }
        return address;
    }

    private void removeCartItem(Long userId, Long cartId) {
        if (cartId == null) {
            return;
        }
        CartItem cartItem = cartItemMapper.selectById(cartId);
        if (cartItem != null && userId.equals(cartItem.getUserId())) {
            cartItemMapper.deleteById(cartId);
        }
    }

    private List<OrderItem> listItems(Long orderId) {
        return orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, orderId)
                .orderByAsc(OrderItem::getId));
    }

    private Map<String, String> addressMap(Order order) {
        if (order.getReceiverAddress() == null) {
            return null;
        }
        Map<String, String> result = new LinkedHashMap<>();
        result.put("receiver", order.getReceiverName());
        result.put("phone", order.getReceiverPhone());
        result.put("detail", order.getReceiverAddress());
        return result;
    }

    private int requireQuantity(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "商品数量必须大于0");
        }
        return quantity;
    }
}
