package com.tcg.mall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tcg.mall.dto.ExchangeCreateDTO;
import com.tcg.mall.vo.ExchangeProductVO;
import com.tcg.mall.vo.ExchangeRecordVO;

/** 积分商城业务接口。 */
public interface ExchangeService {

    IPage<ExchangeProductVO> pageProducts(int page, int size, String keyword);

    IPage<ExchangeProductVO> pageMerchantProducts(Long merchantId, int page, int size,
                                                   String keyword);

    ExchangeProductVO getProduct(Long productId);

    Long exchange(Long userId, ExchangeCreateDTO request);

    IPage<ExchangeRecordVO> pageUserRecords(Long userId, int page, int size, Integer status);

    ExchangeRecordVO getUserRecord(Long userId, Long recordId);

    void confirmReceipt(Long userId, Long recordId);

    IPage<ExchangeRecordVO> pageMerchantRecords(Long merchantId, int page, int size,
                                                Integer status);

    void ship(Long merchantId, Long recordId);
}
