package com.tcg.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tcg.common.entity.ExchangeProduct;
import com.tcg.common.entity.ExchangeRecord;
import com.tcg.common.entity.PointsRecord;
import com.tcg.common.entity.User;
import com.tcg.common.entity.UserAddress;
import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.ResultCode;
import com.tcg.mall.dto.ExchangeCreateDTO;
import com.tcg.mall.mapper.ExchangeProductMapper;
import com.tcg.mall.mapper.ExchangeRecordMapper;
import com.tcg.mall.mapper.MallPointsRecordMapper;
import com.tcg.mall.mapper.MallUserAddressMapper;
import com.tcg.mall.mapper.MallUserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ExchangeServiceImplTest {

    private ExchangeProductMapper productMapper;
    private ExchangeRecordMapper recordMapper;
    private MallUserMapper userMapper;
    private MallUserAddressMapper addressMapper;
    private MallPointsRecordMapper pointsRecordMapper;
    private ExchangeServiceImpl service;

    @BeforeEach
    void setUp() {
        productMapper = mock(ExchangeProductMapper.class);
        recordMapper = mock(ExchangeRecordMapper.class);
        userMapper = mock(MallUserMapper.class);
        addressMapper = mock(MallUserAddressMapper.class);
        pointsRecordMapper = mock(MallPointsRecordMapper.class);
        service = new ExchangeServiceImpl(productMapper, recordMapper, userMapper,
                addressMapper, pointsRecordMapper, event -> { });
    }

    @Test
    void shouldDeductStockAndPointsAndCreateRecords() {
        ExchangeCreateDTO request = request();
        when(recordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(productMapper.selectById(10L)).thenReturn(product());
        when(addressMapper.selectById(20L)).thenReturn(address());
        when(productMapper.decrementStock(10L, 2)).thenReturn(1);
        when(userMapper.deductAvailablePoints(7L, 400)).thenReturn(1);
        when(recordMapper.insert(any(ExchangeRecord.class))).thenAnswer(invocation -> {
            invocation.<ExchangeRecord>getArgument(0).setId(99L);
            return 1;
        });
        User user = new User();
        user.setAvailablePoints(600);
        when(userMapper.selectById(7L)).thenReturn(user);

        Long recordId = service.exchange(7L, request);

        assertEquals(99L, recordId);
        ArgumentCaptor<PointsRecord> pointsCaptor = ArgumentCaptor.forClass(PointsRecord.class);
        verify(pointsRecordMapper).insert(pointsCaptor.capture());
        assertEquals(-400, pointsCaptor.getValue().getPoints());
        assertEquals(600, pointsCaptor.getValue().getBalanceAfter());
    }

    @Test
    void shouldRejectExchangeWhenPointsAreInsufficient() {
        when(recordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(productMapper.selectById(10L)).thenReturn(product());
        when(addressMapper.selectById(20L)).thenReturn(address());
        when(productMapper.decrementStock(10L, 2)).thenReturn(1);
        when(userMapper.deductAvailablePoints(7L, 400)).thenReturn(0);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> service.exchange(7L, request()));

        assertEquals(ResultCode.POINTS_INSUFFICIENT.getCode(), exception.getCode());
        verify(recordMapper, never()).insert(any(ExchangeRecord.class));
        verify(pointsRecordMapper, never()).insert(any(PointsRecord.class));
    }

    @Test
    void shouldReturnExistingRecordForDuplicateRequest() {
        ExchangeRecord existing = new ExchangeRecord();
        existing.setId(88L);
        when(recordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existing);

        assertEquals(88L, service.exchange(7L, request()));
        verify(productMapper, never()).decrementStock(anyLong(), anyInt());
        verify(userMapper, never()).deductAvailablePoints(anyLong(), anyInt());
    }

    private ExchangeCreateDTO request() {
        ExchangeCreateDTO request = new ExchangeCreateDTO();
        request.setProductId(10L);
        request.setAddressId(20L);
        request.setQuantity(2);
        request.setRequestNo("request-1");
        return request;
    }

    private ExchangeProduct product() {
        ExchangeProduct product = new ExchangeProduct();
        product.setId(10L);
        product.setName("限定卡套");
        product.setPointsRequired(200);
        product.setStock(10);
        product.setStatus(1);
        return product;
    }

    private UserAddress address() {
        UserAddress address = new UserAddress();
        address.setId(20L);
        address.setUserId(7L);
        address.setReceiverName("玩家");
        address.setReceiverPhone("13800000000");
        address.setProvince("上海市");
        address.setCity("上海市");
        address.setDistrict("浦东新区");
        address.setDetailAddress("测试路1号");
        return address;
    }
}
