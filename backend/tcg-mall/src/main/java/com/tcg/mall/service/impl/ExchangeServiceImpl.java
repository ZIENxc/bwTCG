package com.tcg.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tcg.common.entity.ExchangeProduct;
import com.tcg.common.entity.ExchangeRecord;
import com.tcg.common.entity.PointsRecord;
import com.tcg.common.entity.User;
import com.tcg.common.entity.UserAddress;
import com.tcg.common.enums.PointsSourceType;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.messaging.DomainEvent;
import com.tcg.common.messaging.DomainEventPublisher;
import com.tcg.common.messaging.DomainEventTypes;
import com.tcg.common.result.ResultCode;
import com.tcg.mall.dto.ExchangeCreateDTO;
import com.tcg.mall.mapper.ExchangeProductMapper;
import com.tcg.mall.mapper.ExchangeRecordMapper;
import com.tcg.mall.mapper.MallPointsRecordMapper;
import com.tcg.mall.mapper.MallUserAddressMapper;
import com.tcg.mall.mapper.MallUserMapper;
import com.tcg.mall.service.ExchangeService;
import com.tcg.mall.vo.ExchangeProductVO;
import com.tcg.mall.vo.ExchangeRecordVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/** 积分商城业务实现。 */
@Service
@RequiredArgsConstructor
public class ExchangeServiceImpl implements ExchangeService {

    private static final int STATUS_PENDING_SHIPMENT = 1;
    private static final int STATUS_SHIPPED = 2;
    private static final int STATUS_COMPLETED = 3;
    private static final DateTimeFormatter NO_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final ExchangeProductMapper productMapper;
    private final ExchangeRecordMapper recordMapper;
    private final MallUserMapper userMapper;
    private final MallUserAddressMapper addressMapper;
    private final MallPointsRecordMapper pointsRecordMapper;
    private final DomainEventPublisher eventPublisher;

    @Override
    public IPage<ExchangeProductVO> pageProducts(int page, int size, String keyword) {
        return convertProductPage(productMapper.selectPage(Page.of(page, size),
                new LambdaQueryWrapper<ExchangeProduct>()
                        .eq(ExchangeProduct::getStatus, 1)
                        .like(hasText(keyword), ExchangeProduct::getName, keyword)
                        .orderByDesc(ExchangeProduct::getCreateTime)));
    }

    @Override
    public IPage<ExchangeProductVO> pageMerchantProducts(Long merchantId, int page, int size,
                                                          String keyword) {
        return convertProductPage(productMapper.selectPage(Page.of(page, size),
                new LambdaQueryWrapper<ExchangeProduct>()
                        .eq(ExchangeProduct::getMerchantId, merchantId)
                        .like(hasText(keyword), ExchangeProduct::getName, keyword)
                        .orderByDesc(ExchangeProduct::getCreateTime)));
    }

    @Override
    public ExchangeProductVO getProduct(Long productId) {
        ExchangeProduct product = productMapper.selectById(productId);
        if (product == null || !Integer.valueOf(1).equals(product.getStatus())) {
            throw new BusinessException(ResultCode.EXCHANGE_PRODUCT_NOT_EXIST);
        }
        return convertProduct(product);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long exchange(Long userId, ExchangeCreateDTO request) {
        ExchangeRecord duplicate = recordMapper.selectOne(new LambdaQueryWrapper<ExchangeRecord>()
                .eq(ExchangeRecord::getUserId, userId)
                .eq(ExchangeRecord::getRequestNo, request.getRequestNo().trim())
                .last("LIMIT 1"));
        if (duplicate != null) {
            return duplicate.getId();
        }

        ExchangeProduct product = productMapper.selectById(request.getProductId());
        if (product == null || !Integer.valueOf(1).equals(product.getStatus())) {
            throw new BusinessException(ResultCode.EXCHANGE_PRODUCT_NOT_EXIST);
        }
        UserAddress address = requireAddress(userId, request.getAddressId());
        int quantity = request.getQuantity() == null ? 1 : request.getQuantity();
        int pointsCost;
        try {
            pointsCost = Math.multiplyExact(product.getPointsRequired(), quantity);
        } catch (ArithmeticException exception) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "兑换积分计算超出范围");
        }

        if (productMapper.decrementStock(product.getId(), quantity) == 0) {
            throw new BusinessException(ResultCode.EXCHANGE_STOCK_INSUFFICIENT);
        }
        if (userMapper.deductAvailablePoints(userId, pointsCost) == 0) {
            throw new BusinessException(ResultCode.POINTS_INSUFFICIENT);
        }

        ExchangeRecord record = buildRecord(userId, product, address, request, quantity, pointsCost);
        recordMapper.insert(record);

        User user = userMapper.selectById(userId);
        PointsRecord pointsRecord = new PointsRecord();
        pointsRecord.setUserId(userId);
        pointsRecord.setPoints(-pointsCost);
        pointsRecord.setSourceType(PointsSourceType.EXCHANGE.getCode());
        pointsRecord.setSourceId(record.getId());
        pointsRecord.setDescription("兑换商品：" + product.getName());
        pointsRecord.setBalanceAfter(user.getAvailablePoints());
        pointsRecordMapper.insert(pointsRecord);
        eventPublisher.publish(DomainEvent.create(DomainEventTypes.EXCHANGE_CREATED, "exchange",
                record.getId(), Map.of(
                        "recordId", record.getId(),
                        "exchangeNo", record.getExchangeNo(),
                        "userId", userId,
                        "productId", product.getId(),
                        "pointsCost", pointsCost)));
        return record.getId();
    }

    @Override
    public IPage<ExchangeRecordVO> pageUserRecords(Long userId, int page, int size, Integer status) {
        IPage<ExchangeRecord> source = recordMapper.selectPage(Page.of(page, size),
                new LambdaQueryWrapper<ExchangeRecord>()
                        .eq(ExchangeRecord::getUserId, userId)
                        .eq(status != null, ExchangeRecord::getStatus, status)
                        .orderByDesc(ExchangeRecord::getCreateTime));
        return convertRecordPage(source);
    }

    @Override
    public ExchangeRecordVO getUserRecord(Long userId, Long recordId) {
        return convertRecord(requireUserRecord(userId, recordId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmReceipt(Long userId, Long recordId) {
        ExchangeRecord record = requireUserRecord(userId, recordId);
        if (!Integer.valueOf(STATUS_SHIPPED).equals(record.getStatus())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "只有已发货的兑换单可以确认收货");
        }
        if (updateRecordStatus(recordId, STATUS_SHIPPED, STATUS_COMPLETED) == 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "只有已发货的兑换单可以确认收货");
        }
        eventPublisher.publish(DomainEvent.create(DomainEventTypes.EXCHANGE_COMPLETED, "exchange",
                recordId, Map.of("recordId", recordId, "userId", userId)));
    }

    @Override
    public IPage<ExchangeRecordVO> pageMerchantRecords(Long merchantId, int page, int size,
                                                       Integer status) {
        return convertRecordPage(recordMapper.selectMerchantPage(Page.of(page, size), merchantId, status));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ship(Long merchantId, Long recordId) {
        ExchangeRecord record = requireMerchantRecord(merchantId, recordId);
        int updated = updateRecordStatus(recordId, STATUS_PENDING_SHIPMENT, STATUS_SHIPPED);
        if (updated == 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "只有待发货的兑换单可以发货");
        }
        eventPublisher.publish(DomainEvent.create(DomainEventTypes.EXCHANGE_SHIPPED, "exchange",
                recordId, Map.of(
                        "recordId", recordId,
                        "userId", record.getUserId(),
                        "merchantId", merchantId)));
    }

    private ExchangeRecord buildRecord(Long userId, ExchangeProduct product, UserAddress address,
                                       ExchangeCreateDTO request, int quantity, int pointsCost) {
        ExchangeRecord record = new ExchangeRecord();
        record.setExchangeNo(generateExchangeNo());
        record.setRequestNo(request.getRequestNo().trim());
        record.setUserId(userId);
        record.setExchangeProductId(product.getId());
        record.setProductName(product.getName());
        record.setProductImage(product.getImage());
        record.setPointsCost(pointsCost);
        record.setQuantity(quantity);
        record.setStatus(STATUS_PENDING_SHIPMENT);
        record.setReceiverName(address.getReceiverName());
        record.setReceiverPhone(address.getReceiverPhone());
        record.setReceiverAddress(addressText(address));
        record.setRemark(request.getRemark());
        return record;
    }

    private UserAddress requireAddress(Long userId, Long addressId) {
        UserAddress address = addressId == null ? null : addressMapper.selectById(addressId);
        if (address == null || !userId.equals(address.getUserId())) {
            throw new BusinessException(ResultCode.ADDRESS_NOT_EXIST);
        }
        return address;
    }

    private ExchangeRecord requireUserRecord(Long userId, Long recordId) {
        ExchangeRecord record = recordMapper.selectById(recordId);
        if (record == null || !userId.equals(record.getUserId())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "兑换记录不存在");
        }
        return record;
    }

    private ExchangeRecord requireMerchantRecord(Long merchantId, Long recordId) {
        if (recordMapper.countMerchantRecord(recordId, merchantId) == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND, "兑换记录不存在");
        }
        return recordMapper.selectById(recordId);
    }

    private int updateRecordStatus(Long recordId, int sourceStatus, int targetStatus) {
        return recordMapper.update(null, new LambdaUpdateWrapper<ExchangeRecord>()
                .eq(ExchangeRecord::getId, recordId)
                .eq(ExchangeRecord::getStatus, sourceStatus)
                .set(ExchangeRecord::getStatus, targetStatus));
    }

    private IPage<ExchangeProductVO> convertProductPage(IPage<ExchangeProduct> source) {
        Page<ExchangeProductVO> target = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        target.setRecords(source.getRecords().stream().map(this::convertProduct).toList());
        return target;
    }

    private ExchangeProductVO convertProduct(ExchangeProduct product) {
        ExchangeProductVO vo = new ExchangeProductVO();
        vo.setId(product.getId());
        vo.setName(product.getName());
        vo.setCoverImage(product.getImage());
        vo.setDescription(product.getDescription());
        vo.setPointsCost(product.getPointsRequired());
        vo.setStock(product.getStock());
        vo.setExchangedCount(recordMapper.sumExchangedQuantity(product.getId()));
        vo.setStatus(product.getStatus());
        vo.setCreatedAt(product.getCreateTime());
        return vo;
    }

    private IPage<ExchangeRecordVO> convertRecordPage(IPage<ExchangeRecord> source) {
        Page<ExchangeRecordVO> target = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        target.setRecords(source.getRecords().stream().map(this::convertRecord).toList());
        return target;
    }

    private ExchangeRecordVO convertRecord(ExchangeRecord record) {
        User user = userMapper.selectById(record.getUserId());
        ExchangeRecordVO vo = new ExchangeRecordVO();
        vo.setId(record.getId());
        vo.setExchangeNo(record.getExchangeNo());
        vo.setUserId(record.getUserId());
        vo.setNickname(user == null ? null : user.getNickname());
        vo.setProductId(record.getExchangeProductId());
        vo.setProductName(record.getProductName());
        vo.setProductImage(record.getProductImage());
        vo.setPointsCost(record.getPointsCost());
        vo.setQuantity(record.getQuantity());
        vo.setStatus(record.getStatus());
        vo.setReceiver(record.getReceiverName());
        vo.setPhone(record.getReceiverPhone());
        vo.setAddressText(record.getReceiverAddress());
        vo.setRemark(record.getRemark());
        vo.setCreatedAt(record.getCreateTime());
        return vo;
    }

    private String addressText(UserAddress address) {
        return Objects.toString(address.getProvince(), "")
                + Objects.toString(address.getCity(), "")
                + Objects.toString(address.getDistrict(), "")
                + Objects.toString(address.getDetailAddress(), "");
    }

    private String generateExchangeNo() {
        return "EX" + LocalDateTime.now().format(NO_TIME_FORMAT)
                + UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
